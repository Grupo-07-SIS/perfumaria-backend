package com.perfumaria.dto.organizacao;

public class OrganizacaoResponseDTO {

    private Long idOrganizacao;
    private String nome;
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
