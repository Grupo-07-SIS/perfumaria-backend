package com.perfumaria.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class CodigoRecuperacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCodigoRecuperacao;
    @Column(nullable = false, unique = true)
    private Integer codigo;

    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("1")
    private Integer status = 1;

    @ManyToOne
    @JoinColumn(name = "fkUsuario", nullable = false)
    @org.hibernate.annotations.OnDelete(action = org.hibernate.annotations.OnDeleteAction.CASCADE)
    private Usuario usuario;

    public Usuario getUsuario() { return usuario; }

    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Integer getStatus() { return status; }

    public void setStatus(Integer status) { this.status = status; }

    public Long getIdCodigoRecuperacao() {
        return idCodigoRecuperacao;
    }

    public void setIdCodigoRecuperacao(Long idCodigoRecuperacao) {
        this.idCodigoRecuperacao = idCodigoRecuperacao;
    }

    public Integer getCodigo() {
        return codigo;
    }

    public void setCodigo(Integer codigo) {
        this.codigo = codigo;
    }
}
