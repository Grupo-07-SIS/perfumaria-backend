package com.perfumaria.dto.venda;

import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public class FinalizarPedidoRequestDTO {
    @Size(max = 100)
    @Schema(description = "Codigo de rastreio opcional para pedidos WhatsApp; pode ser registrado depois no historico de vendas")
    private String codigoRastreio;

    public String getCodigoRastreio() { return codigoRastreio; }

    public void setCodigoRastreio(String codigoRastreio) { this.codigoRastreio = codigoRastreio; }
}