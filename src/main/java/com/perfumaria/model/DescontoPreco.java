package com.perfumaria.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.math.BigDecimal;

@Entity
public class DescontoPreco {

    @Id
    private Long idDesconto;
    private Long fkProduto;
    private BigDecimal precoMin;
    private BigDecimal precoMax;
    private BigDecimal precoDesconto;
    private BigDecimal precoUni;

    public Long getIdDesconto() {
        return idDesconto;
    }

    public void setIdDesconto(Long idDesconto) {
        this.idDesconto = idDesconto;
    }

    public Long getFkProduto() {
        return fkProduto;
    }

    public void setFkProduto(Long fkProduto) {
        this.fkProduto = fkProduto;
    }

    public BigDecimal getPrecoMin() {
        return precoMin;
    }

    public void setPrecoMin(BigDecimal precoMin) {
        this.precoMin = precoMin;
    }

    public BigDecimal getPrecoMax() {
        return precoMax;
    }

    public void setPrecoMax(BigDecimal precoMax) {
        this.precoMax = precoMax;
    }

    public BigDecimal getPrecoDesconto() {
        return precoDesconto;
    }

    public void setPrecoDesconto(BigDecimal precoDesconto) {
        this.precoDesconto = precoDesconto;
    }

    public BigDecimal getPrecoUni() {
        return precoUni;
    }

    public void setPrecoUni(BigDecimal precoUni) {
        this.precoUni = precoUni;
    }
}
