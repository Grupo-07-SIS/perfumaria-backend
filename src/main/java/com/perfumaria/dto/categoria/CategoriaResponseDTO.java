package com.perfumaria.dto.categoria;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoria retornada pela API")
public class CategoriaResponseDTO {

    @Schema(description = "ID da categoria", example = "1")
    private Long id;

    @Schema(description = "Nome da categoria", example = "Masculino")
    private String nome;

    @Schema(description = "Quantidade de produtos vinculados", example = "12")
    private Integer qtdProdVinculados;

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

    public Integer getQtdProdVinculados() {
        return qtdProdVinculados;
    }

    public void setQtdProdVinculados(Integer qtdProdVinculados) {
        this.qtdProdVinculados = qtdProdVinculados;
    }
}
