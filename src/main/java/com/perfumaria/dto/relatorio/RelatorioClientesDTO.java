package com.perfumaria.dto.relatorio;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Relatório de clientes do período")
public class RelatorioClientesDTO {

    @Schema(description = "Novos clientes cadastrados no período", example = "25")
    private Integer novosClientes;

    @Schema(description = "Clientes ativos (com compras) no período", example = "85")
    private Integer clientesAtivos;

    @Schema(description = "Frequência média de compras por cliente", example = "2.3")
    private Double frequenciaCompras;

    public Integer getNovosClientes() { return novosClientes; }
    public void setNovosClientes(Integer novosClientes) { this.novosClientes = novosClientes; }

    public Integer getClientesAtivos() { return clientesAtivos; }
    public void setClientesAtivos(Integer clientesAtivos) { this.clientesAtivos = clientesAtivos; }

    public Double getFrequenciaCompras() { return frequenciaCompras; }
    public void setFrequenciaCompras(Double frequenciaCompras) { this.frequenciaCompras = frequenciaCompras; }
}
