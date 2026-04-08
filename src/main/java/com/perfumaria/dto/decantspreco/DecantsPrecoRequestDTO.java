package com.perfumaria.dto.decantspreco;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Dados para cadastro ou atualização de preços de decant")
public class DecantsPrecoRequestDTO {

    @Schema(description = "ID do produto associado", example = "1")
    private Long produtoId;

    @Schema(description = "Preço do decant de 2ml", example = "25.00")
    private BigDecimal preco2ml;

    @Schema(description = "Preço do decant de 3ml", example = "35.00")
    private BigDecimal preco3ml;

    @Schema(description = "Preço do decant de 5ml", example = "50.00")
    private BigDecimal preco5ml;

    @Schema(description = "Preço do decant de 10ml", example = "90.00")
    private BigDecimal preco10ml;

    public Long getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(Long produtoId) {
        this.produtoId = produtoId;
    }

    public BigDecimal getPreco2ml() {
        return preco2ml;
    }

    public void setPreco2ml(BigDecimal preco2ml) {
        this.preco2ml = preco2ml;
    }

    public BigDecimal getPreco3ml() {
        return preco3ml;
    }

    public void setPreco3ml(BigDecimal preco3ml) {
        this.preco3ml = preco3ml;
    }

    public BigDecimal getPreco5ml() {
        return preco5ml;
    }

    public void setPreco5ml(BigDecimal preco5ml) {
        this.preco5ml = preco5ml;
    }

    public BigDecimal getPreco10ml() {
        return preco10ml;
    }

    public void setPreco10ml(BigDecimal preco10ml) {
        this.preco10ml = preco10ml;
    }
}
