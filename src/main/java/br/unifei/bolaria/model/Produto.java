package br.unifei.bolaria.model;

import java.math.BigDecimal;

public class Produto {

    private Long id;
    private String nome;
    private String sabor;
    private String tamanho;
    private BigDecimal preco;

    public Produto() {
    }

    public Produto(Long id, String nome, String sabor, String tamanho, BigDecimal preco) {
        this.id = id;
        this.nome = nome;
        this.sabor = sabor;
        this.tamanho = tamanho;
        this.preco = preco;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getSabor() { return sabor; }
    public void setSabor(String sabor) { this.sabor = sabor; }
    public String getTamanho() { return tamanho; }
    public void setTamanho(String tamanho) { this.tamanho = tamanho; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
}
