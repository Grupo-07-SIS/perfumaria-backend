package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "KPIs consolidados do dashboard no período")
public class DashboardKpisDTO {

    private VendasPeriodoDTO vendasPeriodo;
    private IndicadorComparativoDTO faturamentoPeriodo;
    private IndicadorComparativoDTO margemLucro;
    @Schema(description = "Receita liquida sem frete por venda finalizada, em BRL, e variacao percentual em relacao ao periodo anterior")
    private IndicadorComparativoDTO ticketMedio;
    private Long clientesCadastrados;
    private Long produtosCriticos;

    public DashboardKpisDTO(VendasPeriodoDTO vendasPeriodo,
                            IndicadorComparativoDTO faturamentoPeriodo,
                            IndicadorComparativoDTO margemLucro,
                            IndicadorComparativoDTO ticketMedio,
                            Long clientesCadastrados,
                            Long produtosCriticos) {
        this.vendasPeriodo = vendasPeriodo;
        this.faturamentoPeriodo = faturamentoPeriodo;
        this.margemLucro = margemLucro;
        this.ticketMedio = ticketMedio;
        this.clientesCadastrados = clientesCadastrados;
        this.produtosCriticos = produtosCriticos;
    }

    public VendasPeriodoDTO getVendasPeriodo() { return vendasPeriodo; }
    public IndicadorComparativoDTO getFaturamentoPeriodo() { return faturamentoPeriodo; }
    public IndicadorComparativoDTO getMargemLucro() { return margemLucro; }
    public IndicadorComparativoDTO getTicketMedio() { return ticketMedio; }
    public Long getClientesCadastrados() { return clientesCadastrados; }
    public Long getProdutosCriticos() { return produtosCriticos; }

    public static class VendasPeriodoDTO {
        private Long vendas;
        private Double comparacaoPeriodoAnterior;

        public VendasPeriodoDTO(Long vendas, Double comparacaoPeriodoAnterior) {
            this.vendas = vendas;
            this.comparacaoPeriodoAnterior = comparacaoPeriodoAnterior;
        }

        public Long getVendas() { return vendas; }
        public Double getComparacaoPeriodoAnterior() { return comparacaoPeriodoAnterior; }
    }

    public static class IndicadorComparativoDTO {
        private Double valor;
        private Double comparacaoAnterior;

        public IndicadorComparativoDTO(Double valor, Double comparacaoAnterior) {
            this.valor = valor;
            this.comparacaoAnterior = comparacaoAnterior;
        }

        public Double getValor() { return valor; }
        public Double getComparacaoAnterior() { return comparacaoAnterior; }
    }

}
