package com.perfumaria.dto.dashboard;

public class TopProdutoDTO {

    private Long produtoId;
    private String nome;
    private Integer quantidadeVendida;
    private Double receita;

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getQuantidadeVendida() { return quantidadeVendida; }
    public void setQuantidadeVendida(Integer quantidadeVendida) { this.quantidadeVendida = quantidadeVendida; }

    public Double getReceita() { return receita; }
    public void setReceita(Double receita) { this.receita = receita; }
}
