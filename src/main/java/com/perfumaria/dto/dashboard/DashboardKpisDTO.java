package com.perfumaria.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "KPIs consolidados do dashboard no período")
public class DashboardKpisDTO {

    @Schema(description = "Quantidade total de vendas no período com variação vs. período anterior")
    private VariacaoQuantidadeDTO vendasNoPeriodo;

    @Schema(description = "Faturamento total no período com variação vs. período anterior")
    private VariacaoValorDTO faturamentoNoPeriodo;

    @Schema(description = "Margem de lucro no período (valor absoluto e percentual)")
    private MargemLucroResumoDTO margemLucro;

    @Schema(description = "Quantidade de clientes cadastrados no período", example = "18")
    private Integer clientesCadastradosNoPeriodo;

    public VariacaoQuantidadeDTO getVendasNoPeriodo() { return vendasNoPeriodo; }
    public void setVendasNoPeriodo(VariacaoQuantidadeDTO vendasNoPeriodo) { this.vendasNoPeriodo = vendasNoPeriodo; }

    public VariacaoValorDTO getFaturamentoNoPeriodo() { return faturamentoNoPeriodo; }
    public void setFaturamentoNoPeriodo(VariacaoValorDTO faturamentoNoPeriodo) { this.faturamentoNoPeriodo = faturamentoNoPeriodo; }

    public MargemLucroResumoDTO getMargemLucro() { return margemLucro; }
    public void setMargemLucro(MargemLucroResumoDTO margemLucro) { this.margemLucro = margemLucro; }

    public Integer getClientesCadastradosNoPeriodo() { return clientesCadastradosNoPeriodo; }
    public void setClientesCadastradosNoPeriodo(Integer clientesCadastradosNoPeriodo) { this.clientesCadastradosNoPeriodo = clientesCadastradosNoPeriodo; }
}
