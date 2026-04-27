package com.perfumaria.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Organizacao {

    @Id
    private Long idOrganizacao;
    private String nome;
    private Integer limite;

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

    public Integer getLimite() {
        return limite;
    }

    public void setLimite(Integer limite) {
        this.limite = limite;
    }
}
