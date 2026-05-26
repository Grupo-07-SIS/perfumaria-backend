package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Valor monetário no período com variação percentual em relação ao período anterior")
public class VariacaoValorDTO {

    @Schema(description = "Valor no período selecionado", example = "45000.00")
    private Double valor;

    @Schema(description = "Variação percentual em relação ao período imediatamente anterior (positiva = aumento, negativa = queda)", example = "-5.2")
    private Double variacaoPercentual;

    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }

    public Double getVariacaoPercentual() { return variacaoPercentual; }
    public void setVariacaoPercentual(Double variacaoPercentual) { this.variacaoPercentual = variacaoPercentual; }
}
