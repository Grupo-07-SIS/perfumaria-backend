package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Produto no ranking de mais vendidos")
public class TopProdutoDTO {

    @Schema(description = "ID do produto", example = "1")
    private Long produtoId;

    @Schema(description = "Nome do produto", example = "Sauvage Dior")
    private String nome;

    @Schema(description = "Quantidade vendida no período", example = "45")
    private Integer quantidadeVendida;

    @Schema(description = "Receita gerada pelo produto", example = "15750.00")
    private Double receita;

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getQuantidadeVendida() { return quantidadeVendida; }
    public void setQuantidadeVendida(Integer quantidadeVendida) { this.quantidadeVendida = quantidadeVendida; }

    public Double getReceita() { return receita; }
    public void setReceita(Double receita) { this.receita = receita; }
}
