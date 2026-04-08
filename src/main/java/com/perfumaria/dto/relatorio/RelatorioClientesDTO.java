package com.perfumaria.dto.relatorio;

public class RelatorioClientesDTO {

    private Integer novosClientes;
    private Integer clientesAtivos;
    private Double frequenciaCompras;

    public Integer getNovosClientes() { return novosClientes; }
    public void setNovosClientes(Integer novosClientes) { this.novosClientes = novosClientes; }

    public Integer getClientesAtivos() { return clientesAtivos; }
    public void setClientesAtivos(Integer clientesAtivos) { this.clientesAtivos = clientesAtivos; }

    public Double getFrequenciaCompras() { return frequenciaCompras; }
    public void setFrequenciaCompras(Double frequenciaCompras) { this.frequenciaCompras = frequenciaCompras; }
}
