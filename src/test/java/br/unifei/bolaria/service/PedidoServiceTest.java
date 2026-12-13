package br.unifei.bolaria.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.model.Produto;
import br.unifei.bolaria.model.StatusPedido;

class PedidoServiceTest {

    private RepositoriosEmMemoria.Clientes clientes;
    private RepositoriosEmMemoria.Produtos produtos;
    private RepositoriosEmMemoria.Pedidos pedidos;
    private PedidoService service;
    private Cliente cliente;
    private Produto bolo;

    @BeforeEach
    void preparar() {
        clientes = new RepositoriosEmMemoria.Clientes();
        produtos = new RepositoriosEmMemoria.Produtos();
        pedidos = new RepositoriosEmMemoria.Pedidos();
        service = new PedidoService(pedidos, clientes, produtos);
        cliente = clientes.salvar(new Cliente(null, "Maria", "3599999-0000", "Rua A, 10"));
        bolo = produtos.salvar(new Produto(null, "Bolo", "Chocolate", "Médio", new BigDecimal("10.00")));
    }

    private Map<Long, Integer> quantidades(int quantidade) {
        Map<Long, Integer> mapa = new LinkedHashMap<>();
        mapa.put(bolo.getId(), quantidade);
        return mapa;
    }

    private Pedido pedidoCom(StatusPedido status) {
        Pedido pedido = service.criar(cliente.getId(), LocalDateTime.now().plusDays(1), quantidades(1));
        pedido.setStatus(status);
        return pedido;
    }
    @Test
    void cadastroComDataAnteriorAHojeDeveFalhar() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.criar(cliente.getId(), LocalDateTime.now().minusDays(1), quantidades(1)));
        assertEquals("data", erro.getCampo());
        assertTrue(pedidos.listarTodos().isEmpty());
    }

    @Test
    void cadastroSemClienteDeveFalhar() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.criar(null, LocalDateTime.now().plusDays(1), quantidades(1)));
        assertEquals("cliente", erro.getCampo());
    }

    @Test
    void cadastroSemProdutosDeveFalhar() {
        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.criar(cliente.getId(), LocalDateTime.now().plusDays(1), quantidades(0)));
        assertEquals("produtos", erro.getCampo());
        assertTrue(pedidos.listarTodos().isEmpty());
    }

    @Test
    void cadastroValidoSalvaComoPendenteECalculaTotal() {
        Pedido salvo = service.criar(cliente.getId(), LocalDateTime.now().plusDays(1), quantidades(2));

        assertEquals(StatusPedido.PENDENTE, salvo.getStatus());
        assertEquals(0, new BigDecimal("20.00").compareTo(salvo.getTotal()));
        assertEquals(1, pedidos.listarTodos().size());
    }


    @Test
    void statusSegueASequenciaObrigatoria() {
        Pedido pedido = pedidoCom(StatusPedido.PENDENTE);

        service.atualizarStatus(pedido.getId(), StatusPedido.EM_PRODUCAO);
        assertEquals(StatusPedido.EM_PRODUCAO, pedido.getStatus());

        service.atualizarStatus(pedido.getId(), StatusPedido.FINALIZADO);
        assertEquals(StatusPedido.FINALIZADO, pedido.getStatus());

        service.atualizarStatus(pedido.getId(), StatusPedido.ENTREGUE);
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());
    }

    @Test
    void naoPodePularEtapasDoStatus() {
        Pedido pedido = pedidoCom(StatusPedido.PENDENTE);

        assertThrows(RegraNegocioException.class,
                () -> service.atualizarStatus(pedido.getId(), StatusPedido.FINALIZADO));
        assertEquals(StatusPedido.PENDENTE, pedido.getStatus());
    }

    @Test
    void pedidoEntregueNaoAvancaMais() {
        Pedido pedido = pedidoCom(StatusPedido.ENTREGUE);

        assertThrows(RegraNegocioException.class,
                () -> service.atualizarStatus(pedido.getId(), StatusPedido.PENDENTE));
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());
    }


    @Test
    void pedidoPendentePodeSerCancelado() {
        Pedido pedido = pedidoCom(StatusPedido.PENDENTE);

        service.cancelar(pedido.getId());

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        assertEquals(1, pedidos.listarPorCliente(cliente.getId()).size()); // continua no histórico
    }

    @Test
    void pedidoEmProducaoNaoPodeSerCancelado() {
        Pedido pedido = pedidoCom(StatusPedido.EM_PRODUCAO);

        assertThrows(RegraNegocioException.class, () -> service.cancelar(pedido.getId()));
        assertEquals(StatusPedido.EM_PRODUCAO, pedido.getStatus());
    }


    @Test
    void pedidoEmProducaoNaoPodeSerEditado() {
        Pedido pedido = pedidoCom(StatusPedido.EM_PRODUCAO);
        LocalDateTime dataOriginal = pedido.getDataEntrega();

        assertThrows(RegraNegocioException.class,
                () -> service.alterarDataEntrega(pedido.getId(), LocalDateTime.now().plusDays(2)));
        assertEquals(dataOriginal, pedido.getDataEntrega());
    }

    @Test
    void pedidoPendentePodeTerDataAlterada() {
        Pedido pedido = pedidoCom(StatusPedido.PENDENTE);
        LocalDateTime novaData = LocalDateTime.now().plusDays(3);

        service.alterarDataEntrega(pedido.getId(), novaData);

        assertEquals(novaData, pedido.getDataEntrega());
    }

    @Test
    void alterarDataParaOPassadoDeveFalhar() {
        Pedido pedido = pedidoCom(StatusPedido.PENDENTE);

        assertThrows(RegraNegocioException.class,
                () -> service.alterarDataEntrega(pedido.getId(), LocalDateTime.now().minusDays(1)));
    }
}
