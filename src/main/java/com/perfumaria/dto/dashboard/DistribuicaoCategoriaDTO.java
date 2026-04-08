package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Distribuição percentual por categoria")
public class DistribuicaoCategoriaDTO {

    @Schema(description = "Nome da categoria", example = "Masculino")
    private String categoria;

    @Schema(description = "Percentual de participação", example = "35.5")
    private Double percentual;

    @Schema(description = "Total absoluto", example = "42")
    private Double total;

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Double getPercentual() { return percentual; }
    public void setPercentual(Double percentual) { this.percentual = percentual; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
}
