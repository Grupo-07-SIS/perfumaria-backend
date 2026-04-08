package com.perfumaria.dto.relatorio;

public class RelatorioFinanceiroDTO {

    private Double receitaTotal;
    private Double custoTotal;
    private Double margemLucro;

    public Double getReceitaTotal() { return receitaTotal; }
    public void setReceitaTotal(Double receitaTotal) { this.receitaTotal = receitaTotal; }

    public Double getCustoTotal() { return custoTotal; }
    public void setCustoTotal(Double custoTotal) { this.custoTotal = custoTotal; }

    public Double getMargemLucro() { return margemLucro; }
    public void setMargemLucro(Double margemLucro) { this.margemLucro = margemLucro; }
}
