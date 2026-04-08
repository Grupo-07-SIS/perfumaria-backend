package com.perfumaria.dto.relatorio;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Relatório financeiro do período")
public class RelatorioFinanceiroDTO {

    @Schema(description = "Receita total no período", example = "125000.00")
    private Double receitaTotal;

    @Schema(description = "Custo total no período", example = "80000.00")
    private Double custoTotal;

    @Schema(description = "Margem de lucro (receita - custo)", example = "45000.00")
    private Double margemLucro;

    public Double getReceitaTotal() { return receitaTotal; }
    public void setReceitaTotal(Double receitaTotal) { this.receitaTotal = receitaTotal; }

    public Double getCustoTotal() { return custoTotal; }
    public void setCustoTotal(Double custoTotal) { this.custoTotal = custoTotal; }

    public Double getMargemLucro() { return margemLucro; }
    public void setMargemLucro(Double margemLucro) { this.margemLucro = margemLucro; }
}
