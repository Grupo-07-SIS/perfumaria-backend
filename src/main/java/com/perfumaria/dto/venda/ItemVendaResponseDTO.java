package com.perfumaria.dto.venda;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Item de uma venda (response)")
public class ItemVendaResponseDTO {

    @Schema(description = "Nome do produto", example = "Sauvage Dior")
    private String produtoNome;

    @Schema(description = "Quantidade vendida", example = "2")
    private Integer quantidade;

    @Schema(description = "Valor unitário do produto", example = "350.00")
    private Double valorUnitario;

    @Schema(description = "Valor total do item (unitário x quantidade)", example = "700.00")
    private Double valorTotal;

    public String getProdutoNome() {
        return produtoNome;
    }

    public void setProdutoNome(String produtoNome) {
        this.produtoNome = produtoNome;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Double getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(Double valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }
}
