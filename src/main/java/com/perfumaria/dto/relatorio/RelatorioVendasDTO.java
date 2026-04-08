package com.perfumaria.dto.relatorio;

import com.perfumaria.dto.dashboard.TopProdutoDTO;

import java.util.List;

public class RelatorioVendasDTO {

    private String periodoInicio;
    private String periodoFim;
    private Integer quantidadeVendas;
    private Double faturamentoTotal;
    private Double ticketMedio;
    private List<TopProdutoDTO> produtosMaisVendidos;

    public String getPeriodoInicio() { return periodoInicio; }
    public void setPeriodoInicio(String periodoInicio) { this.periodoInicio = periodoInicio; }

    public String getPeriodoFim() { return periodoFim; }
    public void setPeriodoFim(String periodoFim) { this.periodoFim = periodoFim; }

    public Integer getQuantidadeVendas() { return quantidadeVendas; }
    public void setQuantidadeVendas(Integer quantidadeVendas) { this.quantidadeVendas = quantidadeVendas; }

    public Double getFaturamentoTotal() { return faturamentoTotal; }
    public void setFaturamentoTotal(Double faturamentoTotal) { this.faturamentoTotal = faturamentoTotal; }

    public Double getTicketMedio() { return ticketMedio; }
    public void setTicketMedio(Double ticketMedio) { this.ticketMedio = ticketMedio; }

    public List<TopProdutoDTO> getProdutosMaisVendidos() { return produtosMaisVendidos; }
    public void setProdutosMaisVendidos(List<TopProdutoDTO> produtosMaisVendidos) { this.produtosMaisVendidos = produtosMaisVendidos; }
}
