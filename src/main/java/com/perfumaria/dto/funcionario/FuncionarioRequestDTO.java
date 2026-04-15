package com.perfumaria.dto.funcionario;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro ou atualização de funcionário")
public class FuncionarioRequestDTO {

    @Schema(description = "Nome completo do funcionário", example = "Carlos Souza")
    private String nome;

    @Schema(description = "Email do funcionário", example = "carlos@perfumaria.com")
    private String email;

    @Schema(description = "Senha de acesso", example = "senha123")
    private String senha;

    @Schema(description = "ID do tipo de usuário", example = "1")
    private Long fkTipoUsuario;

    @Schema(description = "ID da organização", example = "1")
    private Long fkOrganizacao;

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
}
