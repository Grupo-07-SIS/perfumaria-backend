package com.perfumaria.dto.venda;

import com.perfumaria.model.TipoItemVenda;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Item de uma venda (response)")
public class ItemVendaResponseDTO {

    @Schema(description = "Nome do produto", example = "Sauvage Dior")
    private String produtoNome;

    @Schema(description = "Categoria do produto", example = "Perfume")
    private String categoriaNome;

    @Schema(description = "Quantidade vendida", example = "2")
    private Integer quantidade;

    @Schema(description = "Valor unitário do produto", example = "350.00")
    private Double valorUnitario;

    @Schema(description = "Valor total do item (unitário x quantidade)", example = "700.00")
    private Double valorTotal;

    @Schema(description = "Tipo da apresentacao vendida", example = "DECANT")
    private TipoItemVenda tipoItem;

    @Schema(description = "Volume da apresentacao vendida em ml", example = "5")
    private Integer volumeMl;

    public String getProdutoNome() {
        return produtoNome;
    }

    public void setProdutoNome(String produtoNome) {
        this.produtoNome = produtoNome;
    }

    public String getCategoriaNome() { return categoriaNome; }

    public void setCategoriaNome(String categoriaNome) { this.categoriaNome = categoriaNome; }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Double getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(Double valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public TipoItemVenda getTipoItem() {
        return tipoItem;
    }

    public void setTipoItem(TipoItemVenda tipoItem) {
        this.tipoItem = tipoItem;
    }

    public Integer getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(Integer volumeMl) {
        this.volumeMl = volumeMl;
    }
}
