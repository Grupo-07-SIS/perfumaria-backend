package com.perfumaria.dto.venda;

import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.StatusVenda;
import com.perfumaria.model.TipoDesconto;
import com.perfumaria.model.TipoVenda;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para atualização parcial de uma venda")
public class VendaPatchRequestDTO {

    @Schema(description = "Status da venda", example = "FINALIZADA")
    private StatusVenda status;

    private TipoVenda tipoVenda;
    private CanalVendaOnline canalVendaOnline;
    private TipoDesconto tipoDesconto;

    @Schema(description = "Tipo de pagamento", example = "PIX")
    private String tipoPagamento;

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
}
