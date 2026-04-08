package com.perfumaria.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class CodigoRecuperacao {

    @Id
    private Long idCodigoRecuperacao;
    private Integer codigo;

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
