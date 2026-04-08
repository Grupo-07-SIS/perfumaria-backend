package com.perfumaria.dto.organizacao;

public class OrganizacaoRequestDTO {

    private String nome;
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
