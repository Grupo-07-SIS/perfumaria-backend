package com.perfumaria.dto.organizacao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Dados para cadastro ou atualização de organização")
public class OrganizacaoRequestDTO {

    @Schema(description = "Nome da organização", example = "Perfumaria Central")
    private String nome;

    @NotNull(message = "O limite é obrigatório")
    @Positive(message = "O limite deve ser um valor positivo")
    @Schema(description = "Limite de estoque", example = "50")
    private Integer limite;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getLimite() {
        return limite;
    }

    public void setLimite(Integer limite) {
        this.limite = limite;
    }
}
