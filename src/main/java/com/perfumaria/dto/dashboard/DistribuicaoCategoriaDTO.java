package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Faturamento por categoria")
public class DistribuicaoCategoriaDTO {

    @Schema(description = "Nome da categoria", example = "Masculino")
    private String categoria;

    @Schema(description = "Faturamento total acumulado da categoria", example = "15800.50")
    private Double faturamento;

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Double getFaturamento() { return faturamento; }
    public void setFaturamento(Double faturamento) { this.faturamento = faturamento; }
}
