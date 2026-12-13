package br.unifei.bolaria.repository.jdbc;

import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.repository.ClienteRepositorio;
import br.unifei.bolaria.repository.ErroBancoException;
import br.unifei.bolaria.security.Criptografia;
import br.unifei.bolaria.service.RegraNegocioException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * RNF07 / RE01: nome, telefone e endereço são gravados e lidos cifrados (ver {@link Criptografia}).
 * Como o banco não enxerga o conteúdo, a busca por nome e a ordenação alfabética são feitas
 * em memória, depois de decifrar os registros — aceitável para o volume de uma bolaria local.
 */
public class ClienteJdbc implements ClienteRepositorio {

    /** Código SQLSTATE do PostgreSQL para violação de chave estrangeira. */
    private static final String VIOLACAO_FK = "23503";

    @Override
    public Cliente salvar(Cliente cliente) {
        try (Connection c = Conexao.abrir()) {
            if (cliente.getId() == null) {
                String sql = "INSERT INTO cliente (nome, telefone, endereco) VALUES (?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    preencher(ps, cliente);
                    ps.executeUpdate();
                    try (ResultSet chaves = ps.getGeneratedKeys()) {
                        if (chaves.next()) {
                            cliente.setId(chaves.getLong(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE cliente SET nome = ?, telefone = ?, endereco = ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    preencher(ps, cliente);
                    ps.setLong(4, cliente.getId());
                    ps.executeUpdate();
                }
            }
            return cliente;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao salvar cliente.", e);
        }
    }

    private void preencher(PreparedStatement ps, Cliente cliente) throws SQLException {
        ps.setString(1, Criptografia.cifrar(cliente.getNome()));
        ps.setString(2, Criptografia.cifrar(cliente.getTelefone()));
        ps.setString(3, Criptografia.cifrar(cliente.getEndereco()));
    }

    @Override
    public Optional<Cliente> buscar(long id) {
        String sql = "SELECT id, nome, telefone, endereco FROM cliente WHERE id = ?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(ler(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao buscar cliente.", e);
        }
    }

    @Override
    public List<Cliente> listar(String busca) {
        String sql = "SELECT id, nome, telefone, endereco FROM cliente";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Cliente> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(ler(rs));
            }
            lista.sort(Comparator.comparing(Cliente::getNome, String.CASE_INSENSITIVE_ORDER));
            if (busca != null && !busca.isBlank()) {
                String alvo = busca.trim().toLowerCase();
                lista.removeIf(cliente -> !cliente.getNome().toLowerCase().contains(alvo));
            }
            return lista;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao listar clientes.", e);
        }
    }

    @Override
    public void excluir(long id) {
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement("DELETE FROM cliente WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (VIOLACAO_FK.equals(e.getSQLState())) {
                throw new RegraNegocioException("Não é possível excluir: o cliente possui pedidos no histórico.");
            }
            throw new ErroBancoException("Erro ao excluir cliente.", e);
        }
    }

    static Cliente ler(ResultSet rs) throws SQLException {
        return new Cliente(rs.getLong("id"), Criptografia.decifrar(rs.getString("nome")),
                Criptografia.decifrar(rs.getString("telefone")), Criptografia.decifrar(rs.getString("endereco")));
    }
}
