package com.perfumaria.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVenda;
    private LocalDate dataVenda;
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

    @Enumerated(EnumType.STRING)
    private StatusVenda status;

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

    public LocalDate getDataVenda() {
        return dataVenda;
    }

    public void setDataVenda(LocalDate dataVenda) {
        this.dataVenda = dataVenda;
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

    public StatusVenda getStatus() {
        return status;
    }

    public void setStatus(StatusVenda status) {
        this.status = status;
    }

    public Organizacao getOrganizacao() { return organizacao; }

    public void setOrganizacao(Organizacao organizacao) { this.organizacao = organizacao; }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}
