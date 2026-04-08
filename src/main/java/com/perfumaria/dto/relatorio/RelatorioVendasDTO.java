package com.perfumaria.dto.relatorio;

import com.perfumaria.dto.dashboard.TopProdutoDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Relatório de vendas do período")
public class RelatorioVendasDTO {

    @Schema(description = "Data de início do período", example = "2026-01-01")
    private String periodoInicio;

    @Schema(description = "Data de fim do período", example = "2026-03-31")
    private String periodoFim;

    @Schema(description = "Quantidade total de vendas", example = "350")
    private Integer quantidadeVendas;

    @Schema(description = "Faturamento total no período", example = "125000.00")
    private Double faturamentoTotal;

    @Schema(description = "Ticket médio por venda", example = "357.14")
    private Double ticketMedio;

    @Schema(description = "Top produtos mais vendidos no período")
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
