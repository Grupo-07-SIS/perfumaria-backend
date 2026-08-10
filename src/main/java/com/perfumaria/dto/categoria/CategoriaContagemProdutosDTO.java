package com.perfumaria.dto.categoria;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoria com a quantidade de produtos vinculados")
public class CategoriaContagemProdutosDTO {

    @Schema(description = "Nome da categoria", example = "Masculino")
    private String categoria;

    @Schema(description = "Quantidade de produtos na categoria", example = "42")
    private Integer quantidadeProdutos;

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Integer getQuantidadeProdutos() { return quantidadeProdutos; }
    public void setQuantidadeProdutos(Integer quantidadeProdutos) { this.quantidadeProdutos = quantidadeProdutos; }
}
