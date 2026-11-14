package com.perfumaria.dto.venda;

import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.StatusVenda;
import com.perfumaria.model.TipoDesconto;
import com.perfumaria.model.TipoVenda;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Venda retornada pela API")
public class VendaResponseDTO {

    @Schema(description = "ID da venda", example = "1")
    private Long id;

    @Schema(description = "Nome do cliente", example = "Maria Silva")
    private String clienteNome;

    @Schema(description = "Data e hora da venda (ISO-8601)", type = "string", format = "date-time", example = "2026-04-08T14:30:00")
    private String dataHoraVenda;

    @Schema(description = "Status da venda", example = "FINALIZADA")
    private StatusVenda status;

    @Schema(description = "Tipo de venda", example = "PRESENCIAL")
    private TipoVenda tipoVenda;

    @Schema(description = "Canal da venda online", example = "WHATSAPP")
    private CanalVendaOnline canalVendaOnline;

    @Schema(description = "Tipo do desconto", example = "VALOR")
    private TipoDesconto tipoDesconto;

    @Schema(description = "Desconto aplicado", example = "10.00")
    private Double desconto;

    @Schema(description = "Subtotal da venda", example = "700.00")
    private Double subtotal;

    @Schema(description = "Valor do frete", example = "15.00")
    private Double frete;

    @Schema(description = "Valor total da venda", example = "715.00")
    private Double valorTotal;

    @Schema(description = "Forma de pagamento", example = "PIX")
    private String forma;

    @Schema(description = "Código de rastreio opcional da venda FINALIZADA, ONLINE e WHATSAPP", example = "BR123456789XX")
    private String codigoRastreio;

    @Schema(description = "Valor final após desconto", example = "705.00")
    private Double valorFinal;

    @Schema(description = "Itens da venda")
    private List<ItemVendaResponseDTO> itens;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public void setClienteNome(String clienteNome) {
        this.clienteNome = clienteNome;
    }

    public String getDataHoraVenda() {
        return dataHoraVenda;
    }

    public void setDataHoraVenda(String dataHoraVenda) {
        this.dataHoraVenda = dataHoraVenda;
    }

    public StatusVenda getStatus() {
        return status;
    }

    public void setStatus(StatusVenda status) {
        this.status = status;
    }

    public TipoVenda getTipoVenda() {
        return tipoVenda;
    }

    public void setTipoVenda(TipoVenda tipoVenda) {
        this.tipoVenda = tipoVenda;
    }

    public CanalVendaOnline getCanalVendaOnline() {
        return canalVendaOnline;
    }

    public void setCanalVendaOnline(CanalVendaOnline canalVendaOnline) {
        this.canalVendaOnline = canalVendaOnline;
    }

    public TipoDesconto getTipoDesconto() {
        return tipoDesconto;
    }

    public void setTipoDesconto(TipoDesconto tipoDesconto) {
        this.tipoDesconto = tipoDesconto;
    }

    public Double getDesconto() {
        return desconto;
    }

    public void setDesconto(Double desconto) {
        this.desconto = desconto;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Double getFrete() {
        return frete;
    }

    public void setFrete(Double frete) {
        this.frete = frete;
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

    public String getCodigoRastreio() {
        return codigoRastreio;
    }

    public void setCodigoRastreio(String codigoRastreio) {
        this.codigoRastreio = codigoRastreio;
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
