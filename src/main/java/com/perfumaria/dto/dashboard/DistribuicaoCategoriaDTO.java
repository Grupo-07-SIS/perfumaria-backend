package com.perfumaria.dto.dashboard;

public class DistribuicaoCategoriaDTO {

    private String categoria;
    private Double percentual;
    private Double total;

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Double getPercentual() { return percentual; }
    public void setPercentual(Double percentual) { this.percentual = percentual; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
}
