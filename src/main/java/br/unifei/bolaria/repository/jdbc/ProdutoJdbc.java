package br.unifei.bolaria.repository.jdbc;

import br.unifei.bolaria.model.Produto;
import br.unifei.bolaria.repository.ErroBancoException;
import br.unifei.bolaria.repository.ProdutoRepositorio;
import br.unifei.bolaria.service.RegraNegocioException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdutoJdbc implements ProdutoRepositorio {

    private static final String VIOLACAO_FK = "23503";

    @Override
    public Produto salvar(Produto produto) {
        try (Connection c = Conexao.abrir()) {
            if (produto.getId() == null) {
                String sql = "INSERT INTO produto (nome, sabor, tamanho, preco) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    preencher(ps, produto);
                    ps.executeUpdate();
                    try (ResultSet chaves = ps.getGeneratedKeys()) {
                        if (chaves.next()) {
                            produto.setId(chaves.getLong(1));
                        }
                    }
                }
            } else {
                String sql = "UPDATE produto SET nome = ?, sabor = ?, tamanho = ?, preco = ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    preencher(ps, produto);
                    ps.setLong(5, produto.getId());
                    ps.executeUpdate();
                }
            }
            return produto;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao salvar produto.", e);
        }
    }

    private void preencher(PreparedStatement ps, Produto produto) throws SQLException {
        ps.setString(1, produto.getNome());
        ps.setString(2, produto.getSabor());
        ps.setString(3, produto.getTamanho());
        ps.setBigDecimal(4, produto.getPreco());
    }

    @Override
    public Optional<Produto> buscar(long id) {
        String sql = "SELECT id, nome, sabor, tamanho, preco FROM produto WHERE id = ?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(ler(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao buscar produto.", e);
        }
    }

    @Override
    public List<Produto> listar() {
        try (Connection c = Conexao.abrir(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, nome, sabor, tamanho, preco FROM produto ORDER BY nome, sabor")) {
            List<Produto> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(ler(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao listar produtos.", e);
        }
    }

    @Override
    public long contar() {
        try (Connection c = Conexao.abrir(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM produto")) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao contar produtos.", e);
        }
    }

    @Override
    public void excluir(long id) {
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement("DELETE FROM produto WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (VIOLACAO_FK.equals(e.getSQLState())) {
                throw new RegraNegocioException("Não é possível excluir: o produto já foi usado em pedidos.");
            }
            throw new ErroBancoException("Erro ao excluir produto.", e);
        }
    }

    static Produto ler(ResultSet rs) throws SQLException {
        return new Produto(rs.getLong("id"), rs.getString("nome"), rs.getString("sabor"),
                rs.getString("tamanho"), rs.getBigDecimal("preco"));
    }
}
