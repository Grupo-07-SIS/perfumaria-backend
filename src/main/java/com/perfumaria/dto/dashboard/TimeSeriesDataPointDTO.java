package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ponto de dados em série temporal")
public class TimeSeriesDataPointDTO {

    @Schema(description = "Data do ponto", example = "2026-04-01")
    private String data;

    @Schema(description = "Valor no ponto", example = "1500.00")
    private Double valor;

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }
}
