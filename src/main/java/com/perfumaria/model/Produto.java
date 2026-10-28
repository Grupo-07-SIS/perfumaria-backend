package com.perfumaria.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Formula;

import java.time.LocalDate;

@Entity
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProduto;
    @Column(nullable = false, length = 45)
    private String nome;
    @Column(length = 45)
    private String marca;

    @Column(name = "precoPago")
    private Double precoPago;

    @Column(name = "precoVenda", nullable = false)
    private Double precoVenda;

    @Formula("(precoVenda - precoPago) / nullif(precoPago, 0) * 100.0")
    private Double margem;

    @Column(nullable = false)
    private LocalDate dataCadastro;
    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("1")
    private Integer status;
    private Double volume;

    @Enumerated(EnumType.STRING)
    @Column(length = 45)
    private Genero genero;

    @Enumerated(EnumType.STRING)
    @Column(length = 45)
    private Medida medida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fkTipoProduto", nullable = false)
    private TipoProduto tipoProduto;

    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("0")
    private Integer estoqueAtual;

    @ManyToOne
    @JoinColumn(name = "fkCategoria", nullable = false)
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "Organizacao_idOrganizacao", nullable = false)
    private Organizacao organizacao;

    public Long getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(Long idProduto) {
        this.idProduto = idProduto;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public Double getPrecoPago() {
        return precoPago;
    }

    public void setPrecoPago(Double precoPago) {
        this.precoPago = precoPago;
    }

    public Double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(Double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Double getVolume() {
        return volume;
    }

    public void setVolume(Double volume) {
        this.volume = volume;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public Medida getMedida() {
        return medida;
    }

    public void setMedida(Medida medida) {
        this.medida = medida;
    }

    public void setMedida(String medida) {
        this.medida = medida == null ? null : Medida.valueOf(medida.trim().toUpperCase());
    }

    public TipoProduto getTipoProduto() {
        return tipoProduto;
    }

    public void setTipoProduto(TipoProduto tipoProduto) {
        this.tipoProduto = tipoProduto;
    }

    public Integer getEstoqueAtual() {
        return estoqueAtual;
    }

    public void setEstoqueAtual(Integer estoqueAtual) {
        this.estoqueAtual = estoqueAtual;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Organizacao getOrganizacao() {
        return organizacao;
    }

    public void setOrganizacao(Organizacao organizacao) {
        this.organizacao = organizacao;
    }
}
