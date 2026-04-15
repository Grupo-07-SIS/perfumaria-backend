package com.perfumaria.dto.produto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro ou atualização de produto")
public class ProdutoRequestDTO {

    @Schema(description = "Nome do produto", example = "Sauvage Dior")
    private String nome;

    @Schema(description = "Marca do produto", example = "Dior")
    private String marca;

    @Schema(description = "Preço de venda", example = "350.00")
    private Double precoVenda;

    @Schema(description = "Preço de compra", example = "200.00")
    private Double precoCompra;

    @Schema(description = "Volume em ml", example = "100.0")
    private Double volume;

    @Schema(description = "ID da categoria", example = "1")
    private Long fkCategoria;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public Double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(Double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public Double getPrecoCompra() {
        return precoCompra;
    }

    public void setPrecoCompra(Double precoCompra) {
        this.precoCompra = precoCompra;
    }

    public Double getVolume() {
        return volume;
    }

    public void setVolume(Double volume) {
        this.volume = volume;
    }

    public Long getFkCategoria() {
        return fkCategoria;
    }

    public void setFkCategoria(Long fkCategoria) {
        this.fkCategoria = fkCategoria;
    }
}
