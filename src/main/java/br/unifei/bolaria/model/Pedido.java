package br.unifei.bolaria.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Pedido {

    private Long id;
    private Cliente cliente;
    private final List<ItemPedido> itens = new ArrayList<>();
    private LocalDateTime dataEntrega;
    private StatusPedido status = StatusPedido.PENDENTE;
    private LocalDateTime criadoEm = LocalDateTime.now();

    public void adicionarItem(ItemPedido item) {
        itens.add(item);
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }
    public String getResumoItens() {
        return itens.stream().map(ItemPedido::getDescricao).collect(Collectors.joining("; "));
    }

    public boolean isUrgente() {
        return status == StatusPedido.EM_PRODUCAO
                && dataEntrega.isBefore(LocalDateTime.now().plusHours(2));
    }

    public Long getId() { 
        return id; 
    }
    public void setId(Long id) { 
        this.id = id; 
    }
    public Cliente getCliente() { 
        return cliente; 
    }
    public void setCliente(Cliente cliente) { 
        this.cliente = cliente; 
    }
    public List<ItemPedido> getItens() { 
        return itens; 
    }
    public LocalDateTime getDataEntrega() { 
        return dataEntrega; 
    }
    public void setDataEntrega(LocalDateTime dataEntrega) { 
        this.dataEntrega = dataEntrega; 
    }
    public StatusPedido getStatus() { 
        return status; 
    }
    public void setStatus(StatusPedido status) { 
        this.status = status; 
    }
    public LocalDateTime getCriadoEm() { 
        return criadoEm; 
    }
    public void setCriadoEm(LocalDateTime criadoEm) { 
        this.criadoEm = criadoEm; 
    }
}
