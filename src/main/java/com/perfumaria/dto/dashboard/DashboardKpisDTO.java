package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "KPIs consolidados do período")
public class DashboardKpisDTO {

    @Schema(description = "Quantidade de vendas no período", example = "120")
    private Integer vendasNoPeriodo;

    @Schema(description = "Faturamento total no período", example = "45000.00")
    private Double faturamento;

    @Schema(description = "Ticket médio por venda", example = "375.00")
    private Double ticketMedio;

    @Schema(description = "Quantidade de produtos com estoque crítico", example = "5")
    private Integer estoqueCritico;

    @Schema(description = "Pedidos pendentes de processamento", example = "8")
    private Integer pedidosPendentes;

    @Schema(description = "Pedidos já enviados", example = "95")
    private Integer pedidosEnviados;

    @Schema(description = "Total de pedidos no período", example = "120")
    private Integer totalPedidos;

    @Schema(description = "Taxa de conversão de pedidos (%)", example = "79.17")
    private Double taxaConversao;

    public Integer getVendasNoPeriodo() { return vendasNoPeriodo; }
    public void setVendasNoPeriodo(Integer vendasNoPeriodo) { this.vendasNoPeriodo = vendasNoPeriodo; }

    public Double getFaturamento() { return faturamento; }
    public void setFaturamento(Double faturamento) { this.faturamento = faturamento; }

    public Double getTicketMedio() { return ticketMedio; }
    public void setTicketMedio(Double ticketMedio) { this.ticketMedio = ticketMedio; }

    public Integer getEstoqueCritico() { return estoqueCritico; }
    public void setEstoqueCritico(Integer estoqueCritico) { this.estoqueCritico = estoqueCritico; }

    public Integer getPedidosPendentes() { return pedidosPendentes; }
    public void setPedidosPendentes(Integer pedidosPendentes) { this.pedidosPendentes = pedidosPendentes; }

    public Integer getPedidosEnviados() { return pedidosEnviados; }
    public void setPedidosEnviados(Integer pedidosEnviados) { this.pedidosEnviados = pedidosEnviados; }

    public Integer getTotalPedidos() { return totalPedidos; }
    public void setTotalPedidos(Integer totalPedidos) { this.totalPedidos = totalPedidos; }

    public Double getTaxaConversao() { return taxaConversao; }
    public void setTaxaConversao(Double taxaConversao) { this.taxaConversao = taxaConversao; }
}
