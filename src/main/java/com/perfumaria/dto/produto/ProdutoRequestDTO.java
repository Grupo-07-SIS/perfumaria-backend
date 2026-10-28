package com.perfumaria.dto.produto;

import com.perfumaria.model.Genero;
import com.perfumaria.model.Medida;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro ou atualização de produto")
public class ProdutoRequestDTO {

    @NotBlank(message = "nome é obrigatório")
    @Size(max = 45, message = "nome deve ter no máximo 45 caracteres")
    @Schema(description = "Nome do produto", example = "Sauvage Dior")
    private String nome;

    @Size(max = 45, message = "marca deve ter no máximo 45 caracteres")
    @Schema(description = "Marca do produto", example = "Dior")
    private String marca;

    @NotNull(message = "precoVenda é obrigatório")
    @PositiveOrZero(message = "precoVenda não pode ser negativo")
    @Schema(description = "Preço de venda", example = "350.00")
    private Double precoVenda;

    @PositiveOrZero(message = "precoCompra não pode ser negativo")
    @Schema(description = "Preço de compra", example = "200.00")
    private Double precoCompra;

    @PositiveOrZero(message = "volume não pode ser negativo")
    @Schema(description = "Volume em ml", example = "100.0")
    private Double volume;

    @Schema(description = "Genero do produto", example = "UNISSEX")
    private Genero genero;

    @Schema(description = "Unidade de medida do volume", example = "ML")
    private Medida medida;

    @PositiveOrZero(message = "estoqueAtual não pode ser negativo")
    @Schema(description = "Quantidade atual em estoque", example = "10")
    private Integer estoqueAtual;

    @NotNull(message = "fkCategoria é obrigatório")
    @Schema(description = "ID da categoria", example = "1")
    private Long fkCategoria;

    @Schema(description = "Tipo comercial do produto", example = "PERFUME")
    private String tipoProduto;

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

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public Medida getMedida() {
        return medida;
    }

    public void setMedida(Medida medida) {
        this.medida = medida;
    }

    public Integer getEstoqueAtual() {
        return estoqueAtual;
    }

    public void setEstoqueAtual(Integer estoqueAtual) {
        this.estoqueAtual = estoqueAtual;
    }

    public Long getFkCategoria() {
        return fkCategoria;
    }

    public void setFkCategoria(Long fkCategoria) {
        this.fkCategoria = fkCategoria;
    }

    public String getTipoProduto() {
        return tipoProduto;
    }

    public void setTipoProduto(String tipoProduto) {
        this.tipoProduto = tipoProduto;
    }
}
