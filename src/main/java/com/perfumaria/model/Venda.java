package com.perfumaria.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVenda;
    @Column(nullable = false)
    private LocalDateTime dataHoraVenda;
    private Double valorTotal;
    private Double subtotal;

    @Enumerated(EnumType.STRING)
    private TipoVenda tipoVenda;

    @Enumerated(EnumType.STRING)
    private CanalVendaOnline canalVendaOnline;

    private Double desconto;

    @Enumerated(EnumType.STRING)
    private TipoDesconto tipoDesconto;

    @Column(name = "tipo")
    private String formaPagamento;

    private LocalDateTime dataEnvio;
    private Double valorFrete;

    @Column(length = 100)
    private String codigoRastreio;

    @Enumerated(EnumType.STRING)
    private StatusVenda status;

    @Column(nullable = false)
    private boolean estoqueReservado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fkOrganizacao", nullable = false)
    private Organizacao organizacao;

    @ManyToOne
    @JoinColumn(name = "fkCliente")
    private Cliente cliente;

    public Long getIdVenda() {
        return idVenda;
    }

    public void setIdVenda(Long idVenda) {
        this.idVenda = idVenda;
    }

    public LocalDateTime getDataHoraVenda() { return dataHoraVenda; }

    public void setDataHoraVenda(LocalDateTime dataHoraVenda) { this.dataHoraVenda = dataHoraVenda; }

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public TipoVenda getTipoVenda() {
        return tipoVenda;
    }

    public void setTipoVenda(TipoVenda tipoVenda) {
        this.tipoVenda = tipoVenda;
    }

    public CanalVendaOnline getCanalVendaOnline() {
        return canalVendaOnline;
    }

    public void setCanalVendaOnline(CanalVendaOnline canalVendaOnline) {
        this.canalVendaOnline = canalVendaOnline;
    }

    public Double getDesconto() {
        return desconto;
    }

    public void setDesconto(Double desconto) {
        this.desconto = desconto;
    }

    public TipoDesconto getTipoDesconto() {
        return tipoDesconto;
    }

    public void setTipoDesconto(TipoDesconto tipoDesconto) {
        this.tipoDesconto = tipoDesconto;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    public void setDataEnvio(LocalDateTime dataEnvio) {
        this.dataEnvio = dataEnvio;
    }

    public Double getValorFrete() {
        return valorFrete;
    }

    public void setValorFrete(Double valorFrete) {
        this.valorFrete = valorFrete;
    }

    public String getCodigoRastreio() {
        return codigoRastreio;
    }

    public void setCodigoRastreio(String codigoRastreio) {
        this.codigoRastreio = codigoRastreio;
    }

    public StatusVenda getStatus() {
        return status;
    }

    public void setStatus(StatusVenda status) {
        this.status = status;
    }

    public boolean isEstoqueReservado() { return estoqueReservado; }

    public void setEstoqueReservado(boolean estoqueReservado) { this.estoqueReservado = estoqueReservado; }

    public Organizacao getOrganizacao() { return organizacao; }

    public void setOrganizacao(Organizacao organizacao) { this.organizacao = organizacao; }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}
