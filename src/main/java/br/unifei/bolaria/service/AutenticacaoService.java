package br.unifei.bolaria.service;

import br.unifei.bolaria.model.Usuario;
import br.unifei.bolaria.repository.UsuarioRepositorio;
import br.unifei.bolaria.security.Senhas;
import java.util.Optional;

/** RF01: autenticação por nome e senha. */
public class AutenticacaoService {

    private final UsuarioRepositorio usuarios;

    public AutenticacaoService(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    public Optional<Usuario> autenticar(String nome, String senha) {
        if (nome == null || nome.isBlank() || senha == null || senha.isEmpty()) {
            return Optional.empty();
        }
        return usuarios.buscarPorNome(nome.trim())
                .filter(usuario -> Senhas.confere(senha, usuario.getSenhaHash()));
    }
}
