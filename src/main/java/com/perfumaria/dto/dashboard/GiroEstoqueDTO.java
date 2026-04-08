package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Giro de estoque por produto")
public class GiroEstoqueDTO {

    @Schema(description = "ID do produto", example = "1")
    private Long produtoId;

    @Schema(description = "Nome do produto", example = "Sauvage Dior")
    private String nome;

    @Schema(description = "Índice de giro de estoque", example = "3.5")
    private Double giro;

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getGiro() { return giro; }
    public void setGiro(Double giro) { this.giro = giro; }
}
