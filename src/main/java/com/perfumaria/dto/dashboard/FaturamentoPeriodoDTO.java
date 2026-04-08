package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Faturamento de um período com variação")
public class FaturamentoPeriodoDTO {

    @Schema(description = "Período analisado", example = "2026-03")
    private String periodo;

    @Schema(description = "Valor do faturamento", example = "45000.00")
    private Double valor;

    @Schema(description = "Variação percentual vs período anterior", example = "12.5")
    private Double variacaoPercentual;

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }

    public Double getVariacaoPercentual() { return variacaoPercentual; }
    public void setVariacaoPercentual(Double variacaoPercentual) { this.variacaoPercentual = variacaoPercentual; }
}
