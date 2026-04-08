package com.perfumaria.dto.venda;

import java.util.List;

public class VendaResponseDTO {

    private Long usuarioId;
    private List<ItensVendaResponseDTO> itens;
    private Integer totalItens;
    private Double valorTotal;

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public List<ItensVendaResponseDTO> getItens() {
        return itens;
    }

    public void setItens(List<ItensVendaResponseDTO> itens) {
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
