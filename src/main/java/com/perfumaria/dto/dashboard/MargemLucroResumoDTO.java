package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Margem de lucro no período (valor absoluto e percentual)")
public class MargemLucroResumoDTO {

    @Schema(description = "Valor absoluto da margem de lucro (receita - custo)", example = "12500.00")
    private Double valorAbsoluto;

    @Schema(description = "Percentual da margem de lucro sobre a receita", example = "27.78")
    private Double percentual;

    public Double getValorAbsoluto() { return valorAbsoluto; }
    public void setValorAbsoluto(Double valorAbsoluto) { this.valorAbsoluto = valorAbsoluto; }

    public Double getPercentual() { return percentual; }
    public void setPercentual(Double percentual) { this.percentual = percentual; }
}
