package com.perfumaria.dto.dashboard;

public class FunilVendasDTO {

    private Integer pedidos;
    private Integer ganhos;
    private Double taxaConversao;

    public Integer getPedidos() { return pedidos; }
    public void setPedidos(Integer pedidos) { this.pedidos = pedidos; }

    public Integer getGanhos() { return ganhos; }
    public void setGanhos(Integer ganhos) { this.ganhos = ganhos; }

    public Double getTaxaConversao() { return taxaConversao; }
    public void setTaxaConversao(Double taxaConversao) { this.taxaConversao = taxaConversao; }
}
