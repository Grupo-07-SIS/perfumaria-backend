package com.perfumaria.dto;

import java.util.List;

public class CarrinhoResponseDTO {

    private Long usuarioId;
    private List<CarrinhoItemResponseDTO> itens;
    private Integer totalItens;
    private Double valorTotal;

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public List<CarrinhoItemResponseDTO> getItens() {
        return itens;
    }

    public void setItens(List<CarrinhoItemResponseDTO> itens) {
        this.itens = itens;
    }

    public Integer getTotalItens() {
        return totalItens;
    }

    public void setTotalItens(Integer totalItens) {
        this.totalItens = totalItens;
    }

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }
}
