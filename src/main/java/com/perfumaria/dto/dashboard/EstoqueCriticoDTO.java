package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Produto em situação de estoque crítico")
public class EstoqueCriticoDTO {

    @Schema(description = "Nome do produto", example = "Sauvage Dior")
    private String nome;

    @Schema(description = "Unidades vendidas", example = "45")
    private Integer unidadesVendidas;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getUnidadesVendidas() { return unidadesVendidas; }
    public void setUnidadesVendidas(Integer unidadesVendidas) { this.unidadesVendidas = unidadesVendidas; }
}
