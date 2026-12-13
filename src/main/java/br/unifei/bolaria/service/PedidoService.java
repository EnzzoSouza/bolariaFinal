package br.unifei.bolaria.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import br.unifei.bolaria.model.Cliente;
import br.unifei.bolaria.model.ItemPedido;
import br.unifei.bolaria.model.Pedido;
import br.unifei.bolaria.model.Produto;
import br.unifei.bolaria.model.StatusPedido;
import br.unifei.bolaria.repository.ClienteRepositorio;
import br.unifei.bolaria.repository.PedidoRepositorio;
import br.unifei.bolaria.repository.ProdutoRepositorio;

/** Regras de negócio dos pedidos: RN01 (cancelamento), RN02 (data) e RN03 (sequência de status). */
public class PedidoService {

    private final PedidoRepositorio pedidos;
    private final ClienteRepositorio clientes;
    private final ProdutoRepositorio produtos;

    public PedidoService(PedidoRepositorio pedidos, ClienteRepositorio clientes, ProdutoRepositorio produtos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.produtos = produtos;
    }
    public Pedido criar(Long clienteId, LocalDateTime dataEntrega, Map<Long, Integer> quantidades) {
        if (clienteId == null) {
            throw new RegraNegocioException("Selecione o cliente.", "cliente");
        }
        if (dataEntrega == null) {
            throw new RegraNegocioException("Informe a data e o horário de retirada/entrega.", "data");
        }
        validarData(dataEntrega);

        Cliente cliente = clientes.buscar(clienteId)
                .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado.", "cliente"));

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setDataEntrega(dataEntrega);

        if (quantidades != null) {
            for (Map.Entry<Long, Integer> entrada : quantidades.entrySet()) {
                Integer quantidade = entrada.getValue();
                if (quantidade == null || quantidade <= 0) {
                    continue; // produto não escolhido neste pedido
                }
                Produto produto = produtos.buscar(entrada.getKey())
                        .orElseThrow(() -> new RegraNegocioException("Produto não encontrado.", "produtos"));
                pedido.adicionarItem(new ItemPedido(produto, quantidade, produto.getPreco()));
            }
        }
        if (pedido.getItens().isEmpty()) {
            throw new RegraNegocioException("Adicione ao menos um produto ao pedido.", "produtos");
        }
        return pedidos.salvar(pedido);
    }

    public void alterarDataEntrega(long id, LocalDateTime novaData) {
        Pedido pedido = buscar(id);
        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new RegraNegocioException("Pedidos que já estão em produção (ou além) não podem ser alterados.");
        }
        if (novaData == null) {
            throw new RegraNegocioException("Informe a data e o horário de retirada/entrega.", "data");
        }
        validarData(novaData);
        pedidos.atualizarDataEntrega(id, novaData);
    }

    public void atualizarStatus(long id, StatusPedido destino) {
        Pedido pedido = buscar(id);
        StatusPedido atual = pedido.getStatus();
        StatusPedido proximo = atual.proximo();
        if (destino == null || proximo == null || destino != proximo) {
            String alvo = destino == null ? "?" : destino.getRotulo();
            throw new RegraNegocioException("Transição inválida (" + atual.getRotulo() + " → " + alvo
                    + "). Siga a sequência Pendente → Em produção → Finalizado → Entregue.");
        }
        pedidos.atualizarStatus(id, destino);
    }

    public void cancelar(long id) {
        Pedido pedido = buscar(id);
        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new RegraNegocioException("Somente pedidos com status Pendente podem ser cancelados.");
        }
        pedidos.atualizarStatus(id, StatusPedido.CANCELADO);
    }

    public Pedido buscar(long id) {
        return pedidos.buscar(id).orElseThrow(() -> new RegraNegocioException("Pedido não encontrado."));
    }

    private void validarData(LocalDateTime dataEntrega) {
        if (dataEntrega.toLocalDate().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A data de retirada não pode ser anterior à data atual.", "data");
        }
    }
}
