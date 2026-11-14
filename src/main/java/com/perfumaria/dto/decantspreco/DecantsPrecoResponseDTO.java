package com.perfumaria.dto.decantspreco;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Preços de decant retornados pela API")
public class DecantsPrecoResponseDTO {

    @Schema(description = "ID do registro", example = "1")
    private Long id;

    @Schema(description = "Status (1=ativo, 0=inativo definitivamente)", example = "1")
    private Integer status;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Schema(description = "ID do perfume", example = "1")
    private Long perfumeId;

    @Schema(description = "Nome do perfume", example = "Sauvage Dior")
    private String perfumeNome;

    @Schema(description = "Preço do decant de 2ml", example = "25.00")
    private BigDecimal preco2ml;

    @Schema(description = "Preço do decant de 3ml", example = "35.00")
    private BigDecimal preco3ml;

    @Schema(description = "Preço do decant de 5ml", example = "50.00")
    private BigDecimal preco5ml;

    @Schema(description = "Preço do decant de 10ml", example = "90.00")
    private BigDecimal preco10ml;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPerfumeId() {
        return perfumeId;
    }

    public void setPerfumeId(Long perfumeId) {
        this.perfumeId = perfumeId;
    }

    public String getPerfumeNome() {
        return perfumeNome;
    }

    public void setPerfumeNome(String perfumeNome) {
        this.perfumeNome = perfumeNome;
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
