package com.perfumaria.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;

@Entity
public class Organizacao {

    @Id
    private Long idOrganizacao;
    private String nome;
    @Column(name = "limite")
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
