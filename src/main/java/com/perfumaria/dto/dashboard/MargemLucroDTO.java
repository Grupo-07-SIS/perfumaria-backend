package com.perfumaria.dto.dashboard;

public class MargemLucroDTO {

    private Double receita;
    private Double custo;
    private Double margem;
    private Double margemPercentual;

    public Double getReceita() { return receita; }
    public void setReceita(Double receita) { this.receita = receita; }

    public Double getCusto() { return custo; }
    public void setCusto(Double custo) { this.custo = custo; }

    public Double getMargem() { return margem; }
    public void setMargem(Double margem) { this.margem = margem; }

    public Double getMargemPercentual() { return margemPercentual; }
    public void setMargemPercentual(Double margemPercentual) { this.margemPercentual = margemPercentual; }
}
