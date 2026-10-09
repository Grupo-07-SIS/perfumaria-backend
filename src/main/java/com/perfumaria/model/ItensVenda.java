package com.perfumaria.model;

import jakarta.persistence.*;

@Entity
public class ItensVenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idItensVenda;
    private Integer quantidade;
    private Double precoTotal;
    @Column(name = "custoTotalSnapshot", nullable = false)
    private Double custoTotalSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoItem")
    private TipoItemVenda tipoItem;

    @Column(name = "volumeMl")
    private Integer volumeMl;

    @Column(name = "valorUnitario")
    private Double valorUnitario;

    @Column(name = "nomeItem")
    private String nomeItem;

    @ManyToOne
    @JoinColumn(name = "fkProduto")
    private Produto produto;

    @ManyToOne
    @JoinColumn(name = "fkCliente")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "fkVenda")
    private Venda venda;

    public Long getIdItensVenda() {
        return idItensVenda;
    }

    public void setIdItensVenda(Long idItensVenda) {
        this.idItensVenda = idItensVenda;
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

    public Double getCustoTotalSnapshot() { return custoTotalSnapshot; }

    public void setCustoTotalSnapshot(Double custoTotalSnapshot) { this.custoTotalSnapshot = custoTotalSnapshot; }

    public TipoItemVenda getTipoItem() {
        return tipoItem;
    }

    public void setTipoItem(TipoItemVenda tipoItem) {
        this.tipoItem = tipoItem;
    }

    public Integer getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(Integer volumeMl) {
        this.volumeMl = volumeMl;
    }

    public Double getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(Double valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public String getNomeItem() {
        return nomeItem;
    }

    public void setNomeItem(String nomeItem) {
        this.nomeItem = nomeItem;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Venda getVenda() {
        return venda;
    }

    public void setVenda(Venda venda) {
        this.venda = venda;
    }
}
