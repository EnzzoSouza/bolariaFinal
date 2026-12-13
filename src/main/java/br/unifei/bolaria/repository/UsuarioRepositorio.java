package br.unifei.bolaria.repository;

import br.unifei.bolaria.model.Usuario;
import java.util.Optional;

public interface UsuarioRepositorio {
    Optional<Usuario> buscarPorNome(String nome);
    long contar();
    Usuario salvar(Usuario usuario);
}
