package com.perfumaria.dto.venda;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para atualização parcial de uma venda")
public class VendaPatchRequestDTO {

    @Schema(description = "Status da venda", example = "FINALIZADA")
    private String status;

    @Schema(description = "Tipo de pagamento", example = "PIX")
    private String tipoPagamento;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTipoPagamento() {
        return tipoPagamento;
    }

    public void setTipoPagamento(String tipoPagamento) {
        this.tipoPagamento = tipoPagamento;
    }
}
