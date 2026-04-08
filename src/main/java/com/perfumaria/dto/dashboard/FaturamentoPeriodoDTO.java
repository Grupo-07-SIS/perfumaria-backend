package com.perfumaria.dto.dashboard;

public class FaturamentoPeriodoDTO {

    private String periodo;
    private Double valor;
    private Double variacaoPercentual;

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }

    public Double getVariacaoPercentual() { return variacaoPercentual; }
    public void setVariacaoPercentual(Double variacaoPercentual) { this.variacaoPercentual = variacaoPercentual; }
}
