package com.perfumaria.dto.bodysplashpreco;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

@Schema(description = "Dados para cadastro ou atualização de preços de body splash")
public class BodySplashPrecoRequestDTO {

    @NotNull
    @Schema(description = "ID do produto associado", example = "1")
    private Long produtoId;

    @Schema(description = "Preço do body splash de 10ml", example = "20.00")
    @PositiveOrZero @Digits(integer = 8, fraction = 2)
    private BigDecimal preco10ml;

    @Schema(description = "Preço do body splash de 15ml", example = "30.00")
    @PositiveOrZero @Digits(integer = 8, fraction = 2)
    private BigDecimal preco15ml;

    @Schema(description = "Preço do body splash de 20ml", example = "40.00")
    @PositiveOrZero @Digits(integer = 8, fraction = 2)
    private BigDecimal preco20ml;

    @Schema(description = "Preço do body splash de 25ml", example = "50.00")
    @PositiveOrZero @Digits(integer = 8, fraction = 2)
    private BigDecimal preco25ml;

    @Schema(description = "Preço do body splash de 30ml", example = "60.00")
    @PositiveOrZero @Digits(integer = 8, fraction = 2)
    private BigDecimal preco30ml;

    public Long getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(Long produtoId) {
        this.produtoId = produtoId;
    }

    public BigDecimal getPreco10ml() {
        return preco10ml;
    }

    public void setPreco10ml(BigDecimal preco10ml) {
        this.preco10ml = preco10ml;
    }

    public BigDecimal getPreco15ml() {
        return preco15ml;
    }

    public void setPreco15ml(BigDecimal preco15ml) {
        this.preco15ml = preco15ml;
    }

    public BigDecimal getPreco20ml() {
        return preco20ml;
    }

    public void setPreco20ml(BigDecimal preco20ml) {
        this.preco20ml = preco20ml;
    }

    public BigDecimal getPreco25ml() {
        return preco25ml;
    }

    public void setPreco25ml(BigDecimal preco25ml) {
        this.preco25ml = preco25ml;
    }

    public BigDecimal getPreco30ml() {
        return preco30ml;
    }

    public void setPreco30ml(BigDecimal preco30ml) {
        this.preco30ml = preco30ml;
    }
}
