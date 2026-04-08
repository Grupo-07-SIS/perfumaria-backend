package com.perfumaria.dto.organizacao;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro ou atualização de organização")
public class OrganizacaoRequestDTO {

    @Schema(description = "Nome da organização", example = "Perfumaria Central")
    private String nome;

    @Schema(description = "Parâmetro ideal de estoque", example = "50")
    private Integer parametroIdeal;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getParametroIdeal() {
        return parametroIdeal;
    }

    public void setParametroIdeal(Integer parametroIdeal) {
        this.parametroIdeal = parametroIdeal;
    }
}
