package com.perfumaria.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class TipoUsuario {

    @Id
    private Long idTipoUsuario;
    private String funcao;

    public Long getIdTipoUsuario() {
        return idTipoUsuario;
    }

    public void setIdTipoUsuario(Long idTipoUsuario) {
        this.idTipoUsuario = idTipoUsuario;
    }

    public String getFuncao() {
        return funcao;
    }

    public void setFuncao(String funcao) {
        this.funcao = funcao;
    }
}
