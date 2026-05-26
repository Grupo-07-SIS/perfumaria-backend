package com.perfumaria.dto.venda;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Métricas do canal de vendas online")
public class VendasOnlineDTO {

    @Schema(description = "Vendas online pendentes", example = "15")
    private Integer vendasPendentes;

    @Schema(description = "Vendas online finalizadas", example = "82")
    private Integer vendasFinalizadas;

    @Schema(description = "Total de pedidos online", example = "100")
    private Integer totalPedidos;

    public Integer getVendasPendentes() { return vendasPendentes; }
    public void setVendasPendentes(Integer vendasPendentes) { this.vendasPendentes = vendasPendentes; }

    public Integer getVendasFinalizadas() { return vendasFinalizadas; }
    public void setVendasFinalizadas(Integer vendasFinalizadas) { this.vendasFinalizadas = vendasFinalizadas; }

    public Integer getTotalPedidos() { return totalPedidos; }
    public void setTotalPedidos(Integer totalPedidos) { this.totalPedidos = totalPedidos; }
}
