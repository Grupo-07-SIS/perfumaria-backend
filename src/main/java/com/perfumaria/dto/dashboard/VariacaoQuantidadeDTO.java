package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Quantidade no período com variação percentual em relação ao período anterior")
public class VariacaoQuantidadeDTO {

    @Schema(description = "Quantidade no período selecionado", example = "120")
    private Integer quantidade;

    @Schema(description = "Variação percentual em relação ao período imediatamente anterior (positiva = aumento, negativa = queda)", example = "12.5")
    private Double variacaoPercentual;

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public Double getVariacaoPercentual() { return variacaoPercentual; }
    public void setVariacaoPercentual(Double variacaoPercentual) { this.variacaoPercentual = variacaoPercentual; }
}
