package com.perfumaria.dto.funcionario;

public class FuncionarioRequestDTO {

    private String nome;
    private String email;
    private String senha;
    private Long fkTipoUsuario;
    private Long fkOrganizacao;
    private Integer status;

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

    public Long getFkTipoUsuario() {
        return fkTipoUsuario;
    }

    public void setFkTipoUsuario(Long fkTipoUsuario) {
        this.fkTipoUsuario = fkTipoUsuario;
    }

    public Long getFkOrganizacao() {
        return fkOrganizacao;
    }

    public void setFkOrganizacao(Long fkOrganizacao) {
        this.fkOrganizacao = fkOrganizacao;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
