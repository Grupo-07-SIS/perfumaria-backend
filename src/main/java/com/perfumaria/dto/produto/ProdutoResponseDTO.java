package com.perfumaria.dto.produto;

public class ProdutoResponseDTO {

    private Long id;
    private String nome;
    private String marca;
    private Double preco;
    private Double volume;
    private String codigo;
    private Integer status;
    private String dataCadastro;
    private Long fkCategoria;
    private String categoriaNome;
    private Long fkOrganizacao;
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
