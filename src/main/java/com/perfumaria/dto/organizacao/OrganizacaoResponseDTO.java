package com.perfumaria.dto.organizacao;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Organização retornada pela API")
public class OrganizacaoResponseDTO {

    @Schema(description = "ID da organização", example = "1")
    private Long idOrganizacao;

    @Schema(description = "Nome da organização", example = "Perfumaria Central")
    private String nome;

    @Schema(description = "Parâmetro ideal de estoque", example = "50")
    private Integer parametroIdeal;

    public Long getIdOrganizacao() {
        return idOrganizacao;
    }

    public void setIdOrganizacao(Long idOrganizacao) {
        this.idOrganizacao = idOrganizacao;
    }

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
