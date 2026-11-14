package com.perfumaria.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idUsuario;
    @Column(nullable = false, length = 45)
    private String nome;
    @Column(nullable = false, unique = true, length = 45)
    private String email;
    @Column(nullable = false, length = 60)
    private String senha;
    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("1")
    private Integer status;
    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("0")
    private int versaoAutenticacao;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "usuario")
    private java.util.List<PerguntaSegurancaUsuario> perguntasSeguranca = new java.util.ArrayList<>();

    public int getVersaoAutenticacao() { return versaoAutenticacao; }
    public void setVersaoAutenticacao(int versao) { this.versaoAutenticacao = versao; }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public java.util.List<PerguntaSegurancaUsuario> getPerguntasSeguranca() { return perguntasSeguranca; }

    @ManyToOne
    @JoinColumn(name = "fkTipoUsuario", nullable = false)
    private TipoUsuario tipoUsuario;

    @ManyToOne
    @JoinColumn(name = "fkOrganizacao", nullable = false)
    private Organizacao organizacao;

    public UUID getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(UUID idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(TipoUsuario tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public Organizacao getOrganizacao() {
        return organizacao;
    }

    public void setOrganizacao(Organizacao organizacao) {
        this.organizacao = organizacao;
    }
}
