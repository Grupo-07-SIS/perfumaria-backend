package com.perfumaria.dto.categoria;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoria retornada pela API")
public class CategoriaResponseDTO {

    @Schema(description = "ID da categoria", example = "1")
    private Long id;

    @Schema(description = "Nome da categoria", example = "Masculino")
    private String nome;

    @Schema(description = "Status (1=ativo, 0=inativo)", example = "1")
    private Integer status;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
