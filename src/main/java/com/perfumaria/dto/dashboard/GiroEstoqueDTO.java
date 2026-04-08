package com.perfumaria.dto.dashboard;

public class GiroEstoqueDTO {

    private Long produtoId;
    private String nome;
    private Double giro;

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getGiro() { return giro; }
    public void setGiro(Double giro) { this.giro = giro; }
}
