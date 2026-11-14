package com.perfumaria.dto.venda;

import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.StatusVenda;
import com.perfumaria.model.TipoDesconto;
import com.perfumaria.model.TipoVenda;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description = "Dados para atualização parcial de uma venda")
public class VendaPatchRequestDTO {

    @Schema(description = "Status da venda", example = "FINALIZADA")
    private StatusVenda status;

    private TipoVenda tipoVenda;
    private CanalVendaOnline canalVendaOnline;
    private TipoDesconto tipoDesconto;

    @Schema(description = "Tipo de pagamento", example = "PIX")
    @Size(max = 45, message = "O tipo de pagamento deve ter no máximo 45 caracteres")
    private String tipoPagamento;

    @PositiveOrZero(message = "O desconto não pode ser negativo")
    private Double desconto;

    @Size(max = 100)
    @Schema(description = "Código de rastreio opcional. O estado resultante deve ser FINALIZADA, ONLINE e WHATSAPP; pode ser enviado junto com a finalização. Para remover, use DELETE /vendas/{id}/codigo-rastreio.", example = "BR123456789XX")
    private String codigoRastreio;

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

    public String getTipoPagamento() {
        return tipoPagamento;
    }

    public void setTipoPagamento(String tipoPagamento) {
        this.tipoPagamento = tipoPagamento;
    }

    public Double getDesconto() {
        return desconto;
    }

    public void setDesconto(Double desconto) {
        this.desconto = desconto;
    }

    public String getCodigoRastreio() {
        return codigoRastreio;
    }

    public void setCodigoRastreio(String codigoRastreio) {
        this.codigoRastreio = codigoRastreio;
    }
}
