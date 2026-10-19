package com.perfumaria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Organizacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOrganizacao;
    @Column(nullable = false, unique = true, length = 45)
    private String nome;
    @Column(name = "limite")
    private Integer limite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fkDono")
    private Usuario dono;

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

    public Usuario getDono() { return dono; }

    public void setDono(Usuario dono) { this.dono = dono; }
}
