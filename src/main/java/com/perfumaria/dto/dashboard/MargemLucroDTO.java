package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Margem de lucro no período")
public class MargemLucroDTO {

    @Schema(description = "Receita total", example = "45000.00")
    private Double receita;

    @Schema(description = "Custo total", example = "30000.00")
    private Double custo;

    @Schema(description = "Margem absoluta (receita - custo)", example = "15000.00")
    private Double margem;

    @Schema(description = "Margem percentual (%)", example = "33.33")
    private Double margemPercentual;

    public Double getReceita() { return receita; }
    public void setReceita(Double receita) { this.receita = receita; }

    public Double getCusto() { return custo; }
    public void setCusto(Double custo) { this.custo = custo; }

    public Double getMargem() { return margem; }
    public void setMargem(Double margem) { this.margem = margem; }

    public Double getMargemPercentual() { return margemPercentual; }
    public void setMargemPercentual(Double margemPercentual) { this.margemPercentual = margemPercentual; }
}
