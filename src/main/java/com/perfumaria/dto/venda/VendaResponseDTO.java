package com.perfumaria.dto.venda;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Venda retornada pela API")
public class VendaResponseDTO {

    @Schema(description = "ID da venda", example = "1")
    private Long id;

    @Schema(description = "ID do cliente", example = "1")
    private Long clienteId;

    @Schema(description = "Nome do cliente", example = "Maria Silva")
    private String clienteNome;

    @Schema(description = "Data da venda", example = "2026-04-08")
    private String dataVenda;

    @Schema(description = "Data e hora da venda", example = "2026-04-08T14:30:00")
    private String dataHora;

    @Schema(description = "Valor total da venda", example = "250.00")
    private Double valorTotal;

    @Schema(description = "Forma de pagamento", example = "PIX")
    private String forma;

    @Schema(description = "Desconto aplicado", example = "10.00")
    private Double desconto;

    @Schema(description = "Tipo de venda", example = "PRESENCIAL")
    private String tipo;

    @Schema(description = "Valor final após desconto", example = "240.00")
    private Double valorFinal;

    @Schema(description = "Itens da venda")
    private List<ItemVendaResponseDTO> itens;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public void setClienteNome(String clienteNome) {
        this.clienteNome = clienteNome;
    }

    public String getDataVenda() {
        return dataVenda;
    }

    public void setDataVenda(String dataVenda) {
        this.dataVenda = dataVenda;
    }

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public String getForma() {
        return forma;
    }

    public void setForma(String forma) {
        this.forma = forma;
    }

    public Double getDesconto() {
        return desconto;
    }

    public void setDesconto(Double desconto) {
        this.desconto = desconto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Double getValorFinal() {
        return valorFinal;
    }

    public void setValorFinal(Double valorFinal) {
        this.valorFinal = valorFinal;
    }

    public List<ItemVendaResponseDTO> getItens() {
        return itens;
    }

    public void setItens(List<ItemVendaResponseDTO> itens) {
        this.itens = itens;
    }
}
