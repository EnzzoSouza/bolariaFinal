package br.unifei.bolaria.repository;

import br.unifei.bolaria.model.Produto;
import java.util.List;
import java.util.Optional;

public interface ProdutoRepositorio {
    /** Insere (id nulo) ou atualiza o produto. */
    Produto salvar(Produto produto);
    Optional<Produto> buscar(long id);
    List<Produto> listar();
    long contar();
    void excluir(long id);
}
