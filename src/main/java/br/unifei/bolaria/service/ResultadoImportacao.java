package br.unifei.bolaria.service;

import java.util.ArrayList;
import java.util.List;

/** RNF11: relatório de quantas linhas foram importadas e quantas foram rejeitadas, e por quê. */
public class ResultadoImportacao {

    private int importados = 0;
    private final List<String> rejeicoes = new ArrayList<>();

    public void registrarImportado() {
        importados++;
    }

    public void registrarRejeicao(int linhaPlanilha, String motivo) {
        rejeicoes.add("Linha " + linhaPlanilha + ": " + motivo);
    }

    public int getImportados() {
        return importados;
    }

    public int getRejeitados() {
        return rejeicoes.size();
    }

    public List<String> getRejeicoes() {
        return rejeicoes;
    }

    public int getTotal() {
        return importados + getRejeitados();
    }
}
