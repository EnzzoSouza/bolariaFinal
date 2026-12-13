package br.unifei.bolaria.repository.jdbc;

import br.unifei.bolaria.model.Perfil;
import br.unifei.bolaria.model.Usuario;
import br.unifei.bolaria.repository.ErroBancoException;
import br.unifei.bolaria.repository.UsuarioRepositorio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UsuarioJdbc implements UsuarioRepositorio {

    @Override
    public Optional<Usuario> buscarPorNome(String nome) {
        String sql = "SELECT id, nome, senha_hash, perfil FROM usuario WHERE nome = ?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Usuario(rs.getLong("id"), rs.getString("nome"),
                            rs.getString("senha_hash"), Perfil.valueOf(rs.getString("perfil"))));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao buscar usuário.", e);
        }
    }

    @Override
    public long contar() {
        try (Connection c = Conexao.abrir(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuario")) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao contar usuários.", e);
        }
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        String sql = "INSERT INTO usuario (nome, senha_hash, perfil) VALUES (?, ?, ?)";
        try (Connection c = Conexao.abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getSenhaHash());
            ps.setString(3, usuario.getPerfil().name());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    usuario.setId(chaves.getLong(1));
                }
            }
            return usuario;
        } catch (SQLException e) {
            throw new ErroBancoException("Erro ao salvar usuário.", e);
        }
    }
}
