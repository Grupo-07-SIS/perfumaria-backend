package com.perfumaria.dto.venda;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Item de uma venda (request)")
public class ItemVendaRequestDTO {

    @NotNull
    @Schema(description = "ID do produto", example = "1")
    private Long produtoId;

    @NotNull
    @Min(1)
    @Schema(description = "Quantidade vendida", example = "1")
    private Integer quantidade;

    public Long getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(Long produtoId) {
        this.produtoId = produtoId;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
