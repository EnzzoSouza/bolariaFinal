package br.unifei.bolaria.repository;

import br.unifei.bolaria.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteRepositorio {
    /** Insere (id nulo) ou atualiza o cliente. */
    Cliente salvar(Cliente cliente);
    Optional<Cliente> buscar(long id);
    /** Lista em ordem alfabética; se "busca" não for vazio, filtra pelo nome. */
    List<Cliente> listar(String busca);
    void excluir(long id);
}
