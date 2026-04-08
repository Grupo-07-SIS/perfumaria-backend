package com.perfumaria.dto.produto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Produto retornado pela API")
public class ProdutoResponseDTO {

    @Schema(description = "ID do produto", example = "1")
    private Long id;

    @Schema(description = "Nome do produto", example = "Sauvage Dior")
    private String nome;

    @Schema(description = "Marca do produto", example = "Dior")
    private String marca;

    @Schema(description = "Preço unitário", example = "350.00")
    private Double preco;

    @Schema(description = "Volume em ml", example = "100.0")
    private Double volume;

    @Schema(description = "Código do produto", example = "DIOR-SAU-100")
    private String codigo;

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

    public Double getPreco() {
        return preco;
    }

    public void setPreco(Double preco) {
        this.preco = preco;
    }

    public Double getVolume() {
        return volume;
    }

    public void setVolume(Double volume) {
        this.volume = volume;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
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
}
