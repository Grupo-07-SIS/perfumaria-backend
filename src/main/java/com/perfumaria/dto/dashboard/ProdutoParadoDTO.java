package com.perfumaria.dto.dashboard;

public class ProdutoParadoDTO {

    private Long produtoId;
    private String nome;
    private Integer diasSemVenda;

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getDiasSemVenda() { return diasSemVenda; }
    public void setDiasSemVenda(Integer diasSemVenda) { this.diasSemVenda = diasSemVenda; }
}
