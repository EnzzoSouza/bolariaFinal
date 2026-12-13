package br.unifei.bolaria.model;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PedidoTest {

    private Pedido pedido(StatusPedido status, LocalDateTime entrega) {
        Pedido pedido = new Pedido();
        pedido.setStatus(status);
        pedido.setDataEntrega(entrega);
        return pedido;
    }

    @Test
    void emProducaoComEntregaEmMenosDeDuasHorasEUrgente() {
        assertTrue(pedido(StatusPedido.EM_PRODUCAO, LocalDateTime.now().plusMinutes(119)).isUrgente());
    }

    @Test
    void emProducaoComEntregaEmMaisDeDuasHorasNaoEUrgente() {
        assertFalse(pedido(StatusPedido.EM_PRODUCAO, LocalDateTime.now().plusHours(2).plusMinutes(5)).isUrgente());
    }

    @Test
    void pedidoPendenteNuncaEUrgente() {
        assertFalse(pedido(StatusPedido.PENDENTE, LocalDateTime.now().plusMinutes(30)).isUrgente());
    }

    @Test
    void emProducaoAtrasadoContinuaUrgente() {
        assertTrue(pedido(StatusPedido.EM_PRODUCAO, LocalDateTime.now().minusMinutes(10)).isUrgente());
    }

    @Test
    void sequenciaDeStatusEFixa() {
        assertEquals(StatusPedido.EM_PRODUCAO, StatusPedido.PENDENTE.proximo());
        assertEquals(StatusPedido.FINALIZADO, StatusPedido.EM_PRODUCAO.proximo());
        assertEquals(StatusPedido.ENTREGUE, StatusPedido.FINALIZADO.proximo());
        assertNull(StatusPedido.ENTREGUE.proximo());
        assertNull(StatusPedido.CANCELADO.proximo());
    }
}
