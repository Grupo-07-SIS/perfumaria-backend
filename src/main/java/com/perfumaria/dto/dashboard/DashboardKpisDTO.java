package com.perfumaria.dto.dashboard;

import com.perfumaria.model.StatusVenda;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(description = "KPIs consolidados do dashboard no período")
public class DashboardKpisDTO {

    @Schema(description = "Faturamento total das vendas finalizadas no período", example = "2599.60")
    private Double faturamentoTotal;

    @Schema(description = "Quantidade de vendas no período", example = "4")
    private Long totalVendas;

    @Schema(description = "Valor médio das vendas finalizadas no período", example = "649.90")
    private Double ticketMedio;

    @Schema(description = "Quantidade total de produtos cadastrados", example = "12")
    private Long totalProdutos;

    @Schema(description = "Quantidade total de clientes cadastrados", example = "8")
    private Long totalClientes;

    @Schema(description = "Quantidade de produtos com cinco unidades ou menos em estoque", example = "3")
    private Long estoqueCritico;

    @Schema(description = "Quantidade de vendas no período agrupada por status")
    private Map<StatusVenda, Long> vendasPorStatus;

    public DashboardKpisDTO(Double faturamentoTotal, Long totalVendas, Double ticketMedio,
                            Long totalProdutos, Long totalClientes, Long estoqueCritico,
                            Map<StatusVenda, Long> vendasPorStatus) {
        this.faturamentoTotal = faturamentoTotal;
        this.totalVendas = totalVendas;
        this.ticketMedio = ticketMedio;
        this.totalProdutos = totalProdutos;
        this.totalClientes = totalClientes;
        this.estoqueCritico = estoqueCritico;
        this.vendasPorStatus = vendasPorStatus;
    }

    public Double getFaturamentoTotal() { return faturamentoTotal; }
    public void setFaturamentoTotal(Double faturamentoTotal) { this.faturamentoTotal = faturamentoTotal; }

    public Long getTotalVendas() { return totalVendas; }
    public void setTotalVendas(Long totalVendas) { this.totalVendas = totalVendas; }

    public Double getTicketMedio() { return ticketMedio; }
    public void setTicketMedio(Double ticketMedio) { this.ticketMedio = ticketMedio; }

    public Long getTotalProdutos() { return totalProdutos; }
    public void setTotalProdutos(Long totalProdutos) { this.totalProdutos = totalProdutos; }

    public Long getTotalClientes() { return totalClientes; }
    public void setTotalClientes(Long totalClientes) { this.totalClientes = totalClientes; }

    public Long getEstoqueCritico() { return estoqueCritico; }
    public void setEstoqueCritico(Long estoqueCritico) { this.estoqueCritico = estoqueCritico; }

    public Map<StatusVenda, Long> getVendasPorStatus() { return vendasPorStatus; }
    public void setVendasPorStatus(Map<StatusVenda, Long> vendasPorStatus) { this.vendasPorStatus = vendasPorStatus; }
}
