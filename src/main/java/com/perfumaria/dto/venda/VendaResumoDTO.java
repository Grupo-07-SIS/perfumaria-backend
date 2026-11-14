package com.perfumaria.dto.venda;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumo geral consolidado das vendas")
public class VendaResumoDTO {

    @Schema(description = "Total de vendas registradas", example = "320")
    private Integer totalVendas;

    @Schema(description = "Quantidade de vendas finalizadas", example = "280")
    private Integer vendasFinalizadas;

    @Schema(description = "Quantidade de vendas canceladas", example = "12")
    private Integer vendasCanceladas;

    @Schema(description = "Quantidade de vendas pendentes", example = "28")
    private Integer vendasPendentes;

    @Schema(description = "Faturamento total acumulado das vendas finalizadas (com desconto e frete)", example = "125300.50")
    private Double faturamentoTotal;

    public Integer getTotalVendas() { return totalVendas; }
    public void setTotalVendas(Integer totalVendas) { this.totalVendas = totalVendas; }

    public Integer getVendasFinalizadas() { return vendasFinalizadas; }
    public void setVendasFinalizadas(Integer vendasFinalizadas) { this.vendasFinalizadas = vendasFinalizadas; }

    public Integer getVendasCanceladas() { return vendasCanceladas; }
    public void setVendasCanceladas(Integer vendasCanceladas) { this.vendasCanceladas = vendasCanceladas; }

    public Integer getVendasPendentes() { return vendasPendentes; }
    public void setVendasPendentes(Integer vendasPendentes) { this.vendasPendentes = vendasPendentes; }

    public Double getFaturamentoTotal() { return faturamentoTotal; }
    public void setFaturamentoTotal(Double faturamentoTotal) { this.faturamentoTotal = faturamentoTotal; }
}
