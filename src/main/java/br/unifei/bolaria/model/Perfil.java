package br.unifei.bolaria.model;

public enum Perfil {
    ADMINISTRADOR("Administrador"),
    PADEIRO("Padeiro");

    private final String rotulo;

    Perfil(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
