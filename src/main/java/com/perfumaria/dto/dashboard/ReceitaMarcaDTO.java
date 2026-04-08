package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Receita agrupada por marca")
public class ReceitaMarcaDTO {

    @Schema(description = "Nome da marca", example = "Dior")
    private String marca;

    @Schema(description = "Receita total da marca", example = "25000.00")
    private Double receita;

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public Double getReceita() { return receita; }
    public void setReceita(Double receita) { this.receita = receita; }
}
