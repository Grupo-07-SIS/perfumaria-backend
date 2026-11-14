package com.perfumaria.dto.venda;

import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.TipoDesconto;
import com.perfumaria.model.TipoVenda;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

@Schema(description = "Dados para registrar ou atualizar uma venda")
public class VendaRequestDTO {

    @NotNull
    @Schema(description = "ID do cliente", example = "1")
    private Long clienteId;

    @Schema(description = "Forma de pagamento", example = "PIX")
    private String forma;

    @Schema(description = "Desconto aplicado ao subtotal; VALOR em BRL ou PERCENTUAL de 0 a 100. Não pode exceder o subtotal.", example = "10.00")
    @PositiveOrZero(message = "O desconto não pode ser negativo")
    private Double desconto;

    @DecimalMin("0.0")
    @Schema(description = "Frete da venda online. Omitido equivale a zero; venda presencial nao aceita frete positivo", example = "15.00")
    private Double frete;

    @Schema(description = "VALOR representa moeda BRL; PERCENTUAL representa percentual do subtotal.", example = "PERCENTUAL")
    private TipoDesconto tipoDesconto;

    @NotNull
    @Schema(description = "Tipo de venda", example = "ONLINE")
    private TipoVenda tipoVenda;

    @Schema(description = "Canal da venda online", example = "WHATSAPP")
    private CanalVendaOnline canalVendaOnline;

    @NotEmpty
    @Valid
    @Schema(description = "Lista de itens da venda", example = "[{\"produtoId\":1,\"quantidade\":1},{\"produtoId\":2,\"quantidade\":2}]")
    private List<ItemVendaRequestDTO> itens;

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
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

    public TipoDesconto getTipoDesconto() {
        return tipoDesconto;
    }

    public Double getFrete() {
        return frete;
    }

    public void setFrete(Double frete) {
        this.frete = frete;
    }

    public void setTipoDesconto(TipoDesconto tipoDesconto) {
        this.tipoDesconto = tipoDesconto;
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

    public List<ItemVendaRequestDTO> getItens() {
        return itens;
    }

    public void setItens(List<ItemVendaRequestDTO> itens) {
        this.itens = itens;
    }
}
