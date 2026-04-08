package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Produto sem vendas no período")
public class ProdutoParadoDTO {

    @Schema(description = "ID do produto", example = "1")
    private Long produtoId;

    @Schema(description = "Nome do produto", example = "Essencial Natura")
    private String nome;

    @Schema(description = "Dias sem registrar venda", example = "45")
    private Integer diasSemVenda;

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getDiasSemVenda() { return diasSemVenda; }
    public void setDiasSemVenda(Integer diasSemVenda) { this.diasSemVenda = diasSemVenda; }
}
