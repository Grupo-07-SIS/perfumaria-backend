package com.perfumaria.dto.decantspreco;

import java.math.BigDecimal;

public class DecantsPrecoResponseDTO {

    private Long id;
    private Long produtoId;
    private String nomeProduto;
    private BigDecimal preco2ml;
    private BigDecimal preco3ml;
    private BigDecimal preco5ml;
    private BigDecimal preco10ml;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(Long produtoId) {
        this.produtoId = produtoId;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public void setNomeProduto(String nomeProduto) {
        this.nomeProduto = nomeProduto;
    }

    public BigDecimal getPreco2ml() {
        return preco2ml;
    }

    public void setPreco2ml(BigDecimal preco2ml) {
        this.preco2ml = preco2ml;
    }

    public BigDecimal getPreco3ml() {
        return preco3ml;
    }

    public void setPreco3ml(BigDecimal preco3ml) {
        this.preco3ml = preco3ml;
    }

    public BigDecimal getPreco5ml() {
        return preco5ml;
    }

    public void setPreco5ml(BigDecimal preco5ml) {
        this.preco5ml = preco5ml;
    }

    public BigDecimal getPreco10ml() {
        return preco10ml;
    }

    public void setPreco10ml(BigDecimal preco10ml) {
        this.preco10ml = preco10ml;
    }
}
