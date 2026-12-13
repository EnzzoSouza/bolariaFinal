package br.unifei.bolaria.repository.jdbc;

import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.model.ItemPedido;
import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.model.Produto;
import br.unifei.bolaria.model.StatusPedido;
import br.unifei.bolaria.repository.ErroBancoException;
import br.unifei.bolaria.repository.PedidoRepositorio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoJdbc implements PedidoRepositorio {

    private static final String SELECT_PEDIDO =
            "SELECT p.id, p.data_entrega, p.status, p.criado_em, "
            + "c.id AS cliente_id, c.nome, c.telefone, c.endereco "
            + "FROM pedido p JOIN cliente c ON c.id = p.cliente_id ";

    @Override
    public Pedido salvar(Pedido pedido) {
        try (Connection c = Conexao.abrir()) {
            c.setAutoCommit(false); // pedido e itens são gravados juntos ou nenhum deles
            try {
                String sqlPedido = "INSERT INTO pedido (cliente_id, data_entrega, status, criado_em) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, pedido.getCliente().getId());
                    ps.setTimestamp(2, Timestamp.valueOf(pedido.getDataEntrega()));
                    ps.setString(3, pedido.getStatus().name());
                    ps.setTimestamp(4, Timestamp.valueOf(pedido.getCriadoEm()));
                    ps.executeUpdate();
                    try (ResultSet chaves = ps.getGeneratedKeys()) {
                        chaves.next();
                        pedido.setId(chaves.getLong(1));
                    }
                }
                String sqlItem = "INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sqlItem)) {
                    for (ItemPedido item : pedido.getItens()) {
                        ps.setLong(1, pedido.getId());
                        ps.setLong(2, item.getProduto().getId());
                        ps.setInt(3, item.getQuantidade());
                        ps.setBigDecimal(4, item.getPrecoUnitario());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
                return pedido;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao salvar pedido.", e);
        }
    }

    @Override
    public void atualizarStatus(long id, StatusPedido status) {
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement("UPDATE pedido SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao atualizar o status do pedido.", e);
        }
    }

    @Override
    public void atualizarDataEntrega(long id, LocalDateTime dataEntrega) {
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement("UPDATE pedido SET data_entrega = ? WHERE id = ?")) {
            ps.setTimestamp(1, Timestamp.valueOf(dataEntrega));
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao atualizar a data do pedido.", e);
        }
    }

    @Override
    public Optional<Pedido> buscar(long id) {
        List<Pedido> lista = consultar(SELECT_PEDIDO + "WHERE p.id = ?", ps -> ps.setLong(1, id));
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    @Override
    public List<Pedido> listarTodos() {
        return consultar(SELECT_PEDIDO + "ORDER BY p.data_entrega DESC", ps -> { });
    }

    @Override
    public List<Pedido> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return consultar(SELECT_PEDIDO + "WHERE p.data_entrega >= ? AND p.data_entrega < ? ORDER BY p.data_entrega",
                ps -> {
                    ps.setTimestamp(1, Timestamp.valueOf(inicio));
                    ps.setTimestamp(2, Timestamp.valueOf(fim));
                });
    }

    @Override
    public List<Pedido> listarPorCliente(long clienteId) {
        return consultar(SELECT_PEDIDO + "WHERE p.cliente_id = ? ORDER BY p.data_entrega DESC",
                ps -> ps.setLong(1, clienteId));
    }

    /** Permite passar os parâmetros de cada consulta sem repetir o código de leitura. */
    @FunctionalInterface
    private interface Parametros {
        void aplicar(PreparedStatement ps) throws SQLException;
    }

    private List<Pedido> consultar(String sql, Parametros parametros) {
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            parametros.aplicar(ps);
            List<Pedido> pedidos = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedido pedido = new Pedido();
                    pedido.setId(rs.getLong("id"));
                    pedido.setDataEntrega(rs.getTimestamp("data_entrega").toLocalDateTime());
                    pedido.setStatus(StatusPedido.valueOf(rs.getString("status")));
                    pedido.setCriadoEm(rs.getTimestamp("criado_em").toLocalDateTime());
                    // RNF07 / RE01: os dados do cliente vêm cifrados do banco (ver ClienteJdbc)
                    pedido.setCliente(new Cliente(rs.getLong("cliente_id"),
                            br.unifei.bolaria.security.Criptografia.decifrar(rs.getString("nome")),
                            br.unifei.bolaria.security.Criptografia.decifrar(rs.getString("telefone")),
                            br.unifei.bolaria.security.Criptografia.decifrar(rs.getString("endereco"))));
                    pedidos.add(pedido);
                }
            }
            for (Pedido pedido : pedidos) {
                carregarItens(c, pedido);
            }
            return pedidos;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao consultar pedidos.", e);
        }
    }

    private void carregarItens(Connection c, Pedido pedido) throws SQLException {
        String sql = "SELECT i.id, i.quantidade, i.preco_unitario, "
                + "pr.id AS produto_id, pr.nome, pr.sabor, pr.tamanho, pr.preco "
                + "FROM item_pedido i JOIN produto pr ON pr.id = i.produto_id WHERE i.pedido_id = ? ORDER BY i.id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, pedido.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produto produto = new Produto(rs.getLong("produto_id"), rs.getString("nome"),
                            rs.getString("sabor"), rs.getString("tamanho"), rs.getBigDecimal("preco"));
                    ItemPedido item = new ItemPedido(produto, rs.getInt("quantidade"), rs.getBigDecimal("preco_unitario"));
                    item.setId(rs.getLong("id"));
                    pedido.adicionarItem(item);
                }
            }
        }
    }
}
