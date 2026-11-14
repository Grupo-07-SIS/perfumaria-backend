package com.perfumaria.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "BodySplashPreco")
public class BodySplashPreco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idBodySplashPreco")
    private Long id;

    @OneToOne
    @JoinColumn(name = "Produto_idProduto", nullable = false, unique = true)
    private Produto produto;

    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("1")
    private Integer status = 1;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Column(precision = 10, scale = 2)
    private BigDecimal preco10ml;
    @Column(precision = 10, scale = 2)
    private BigDecimal preco15ml;
    @Column(precision = 10, scale = 2)
    private BigDecimal preco20ml;
    @Column(precision = 10, scale = 2)
    private BigDecimal preco25ml;
    @Column(precision = 10, scale = 2)
    private BigDecimal preco30ml;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public BigDecimal getPreco10ml() {
        return preco10ml;
    }

    public void setPreco10ml(BigDecimal preco10ml) {
        this.preco10ml = preco10ml;
    }

    public BigDecimal getPreco15ml() {
        return preco15ml;
    }

    public void setPreco15ml(BigDecimal preco15ml) {
        this.preco15ml = preco15ml;
    }

    public BigDecimal getPreco20ml() {
        return preco20ml;
    }

    public void setPreco20ml(BigDecimal preco20ml) {
        this.preco20ml = preco20ml;
    }

    public BigDecimal getPreco25ml() {
        return preco25ml;
    }

    public void setPreco25ml(BigDecimal preco25ml) {
        this.preco25ml = preco25ml;
    }

    public BigDecimal getPreco30ml() {
        return preco30ml;
    }

    public void setPreco30ml(BigDecimal preco30ml) {
        this.preco30ml = preco30ml;
    }
}
