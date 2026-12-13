package br.unifei.bolaria.repository;

import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.model.StatusPedido;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidoRepositorio {
    /** Insere um pedido novo, com seus itens. */
    Pedido salvar(Pedido pedido);
    void atualizarStatus(long id, StatusPedido status);
    void atualizarDataEntrega(long id, LocalDateTime dataEntrega);
    Optional<Pedido> buscar(long id);
    /** Todos os pedidos, do mais recente ao mais antigo. */
    List<Pedido> listarTodos();
    /** Pedidos com entrega em [inicio, fim), em ordem de horário (agenda). */
    List<Pedido> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim);
    /** Histórico do cliente: do pedido mais recente ao mais antigo (RF09). */
    List<Pedido> listarPorCliente(long clienteId);
}
