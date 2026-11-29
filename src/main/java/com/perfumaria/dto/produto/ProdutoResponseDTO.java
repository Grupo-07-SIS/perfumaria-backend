package com.perfumaria.dto.produto;

import com.perfumaria.model.Genero;
import com.perfumaria.model.Medida;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Produto retornado pela API")
public class ProdutoResponseDTO {

    @Schema(description = "ID do produto", example = "1")
    private Long id;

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

    @Schema(description = "Genero do produto", example = "UNISSEX")
    private Genero genero;

    @Schema(description = "Unidade de medida do volume", example = "ML")
    private Medida medida;

    @Schema(description = "Tipo comercial do produto", example = "PERFUME")
    private String tipoProduto;

    @Schema(description = "ID do produto base de uma opção fracionada")
    private Long produtoBaseId;

    @Schema(description = "Volume em ml de uma opção fracionada")
    private Integer volumeMl;

    @Schema(description = "Quantidade atual em estoque", example = "10")
    private Integer estoqueAtual;

    @Schema(description = "Status (1=ativo, 0=inativo)", example = "1")
    private Integer status;

    @Schema(description = "Data de cadastro", example = "2026-01-15")
    private String dataCadastro;

    @Schema(description = "ID da categoria", example = "1")
    private Long fkCategoria;

    @Schema(description = "Nome da categoria", example = "Masculino")
    private String categoriaNome;

    @Schema(description = "ID da organização", example = "1")
    private Long fkOrganizacao;

    @Schema(description = "Nome da organização", example = "Perfumaria Central")
    private String organizacaoNome;

    @Schema(description = "Margem de lucro (%)", example = "42.86")
    private Double margem;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getTipoProduto() {
        return tipoProduto;
    }

    public void setTipoProduto(String tipoProduto) {
        this.tipoProduto = tipoProduto;
    }

    public Long getProdutoBaseId() {
        return produtoBaseId;
    }

    public void setProdutoBaseId(Long produtoBaseId) {
        this.produtoBaseId = produtoBaseId;
    }

    public Integer getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(Integer volumeMl) {
        this.volumeMl = volumeMl;
    }

    public Integer getEstoqueAtual() {
        return estoqueAtual;
    }

    public void setEstoqueAtual(Integer estoqueAtual) {
        this.estoqueAtual = estoqueAtual;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(String dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public Long getFkCategoria() {
        return fkCategoria;
    }

    public void setFkCategoria(Long fkCategoria) {
        this.fkCategoria = fkCategoria;
    }

    public String getCategoriaNome() {
        return categoriaNome;
    }

    public void setCategoriaNome(String categoriaNome) {
        this.categoriaNome = categoriaNome;
    }

    public Long getFkOrganizacao() {
        return fkOrganizacao;
    }

    public void setFkOrganizacao(Long fkOrganizacao) {
        this.fkOrganizacao = fkOrganizacao;
    }

    public String getOrganizacaoNome() {
        return organizacaoNome;
    }

    public void setOrganizacaoNome(String organizacaoNome) {
        this.organizacaoNome = organizacaoNome;
    }

    public Double getMargem() {
        return margem;
    }

    public void setMargem(Double margem) {
        this.margem = margem;
    }
}
