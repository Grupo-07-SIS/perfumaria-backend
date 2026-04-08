package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Métricas do funil de vendas")
public class FunilVendasDTO {

    @Schema(description = "Total de pedidos (entrada do funil)", example = "120")
    private Integer pedidos;

    @Schema(description = "Pedidos concluídos (saída do funil)", example = "95")
    private Integer ganhos;

    @Schema(description = "Taxa de conversão (%)", example = "79.17")
    private Double taxaConversao;

    public Integer getPedidos() { return pedidos; }
    public void setPedidos(Integer pedidos) { this.pedidos = pedidos; }

    public Integer getGanhos() { return ganhos; }
    public void setGanhos(Integer ganhos) { this.ganhos = ganhos; }

    public Double getTaxaConversao() { return taxaConversao; }
    public void setTaxaConversao(Double taxaConversao) { this.taxaConversao = taxaConversao; }
}
