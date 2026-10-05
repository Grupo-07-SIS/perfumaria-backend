package com.perfumaria.dto.produto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Produto resumido para exibicao em selects")
public class ProdutoSelectDTO {

    @Schema(description = "ID do produto", example = "1")
    private Long id;

    @Schema(description = "Nome do produto", example = "Sauvage")
    private String nome;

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
}
