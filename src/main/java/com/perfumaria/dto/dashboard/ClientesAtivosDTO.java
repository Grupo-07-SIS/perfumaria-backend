package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Quantidade de clientes ativos no período")
public class ClientesAtivosDTO {

    @Schema(description = "Período analisado", example = "30dias")
    private String periodo;

    @Schema(description = "Quantidade de clientes ativos", example = "85")
    private Integer quantidade;

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
}
