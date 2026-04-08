package com.perfumaria.dto.dashboard;

public class DashboardKpisDTO {

    private Integer vendasNoPeriodo;
    private Double faturamento;
    private Double ticketMedio;
    private Integer estoqueCritico;
    private Integer pedidosPendentes;
    private Integer pedidosEnviados;
    private Integer totalPedidos;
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
