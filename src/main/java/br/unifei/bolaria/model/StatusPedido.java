package br.unifei.bolaria.model;

public enum StatusPedido {
    PENDENTE("Pendente"),
    EM_PRODUCAO("Em produção"),
    FINALIZADO("Finalizado"),
    ENTREGUE("Entregue"),
    CANCELADO("Cancelado");

    private final String rotulo;

    StatusPedido(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public StatusPedido proximo() {
        return switch (this) {
            case PENDENTE -> EM_PRODUCAO;
            case EM_PRODUCAO -> FINALIZADO;
            case FINALIZADO -> ENTREGUE;
            default -> null;
        };
    }

    public String getAcaoAvancar() {
        return switch (this) {
            case PENDENTE -> "Iniciar produção";
            case EM_PRODUCAO -> "Finalizar";
            case FINALIZADO -> "Marcar como entregue";
            default -> null;
        };
    }
}
