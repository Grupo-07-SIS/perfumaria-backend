package com.perfumaria.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "DecantsPreco")
public class DecantsPreco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idDecantsPreco")
    private Long id;

    @OneToOne
    @JoinColumn(name = "Produto_idProduto", nullable = false)
    private Produto perfume;

    @Column(nullable = false)
    private Integer status = 1;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Column(name = "preco2ml")
    private BigDecimal preco2ml;
    @Column(name = "preco3ml")
    private BigDecimal preco3ml;
    @Column(name = "preco5ml")
    private BigDecimal preco5ml;
    @Column(name = "preco10ml")
    private BigDecimal preco10ml;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produto getPerfume() {
        return perfume;
    }

    public void setPerfume(Produto perfume) {
        this.perfume = perfume;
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
