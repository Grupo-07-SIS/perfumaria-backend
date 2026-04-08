package com.perfumaria.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class ItensVenda {

    @Id
    private Long idItensVenda;
    private Long fkProduto;
    private Long fkVenda;
    private Integer quantidade;
    private Double precoTotal;

    public Long getIdItensVenda() {
        return idItensVenda;
    }

    public void setIdItensVenda(Long idItensVenda) {
        this.idItensVenda = idItensVenda;
    }

    public Long getFkProduto() {
        return fkProduto;
    }

    public void setFkProduto(Long fkProduto) {
        this.fkProduto = fkProduto;
    }

    public Long getFkVenda() {
        return fkVenda;
    }

    public void setFkVenda(Long fkVenda) {
        this.fkVenda = fkVenda;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Double getPrecoTotal() {
        return precoTotal;
    }

    public void setPrecoTotal(Double precoTotal) {
        this.precoTotal = precoTotal;
    }
}
