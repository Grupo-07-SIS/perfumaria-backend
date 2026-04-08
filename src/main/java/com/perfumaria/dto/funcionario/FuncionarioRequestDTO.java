package com.perfumaria.dto.funcionario;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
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

    @Schema(description = "ID da organização vinculada", example = "1")
    private Long fkOrganizacao;

    @Schema(description = "Status do funcionário (1=ativo, 0=inativo)", example = "1")
    private Integer status;

    @Schema(description = "Endereço do funcionário")
    private EnderecoRequestDTO endereco;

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

    public EnderecoRequestDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoRequestDTO endereco) {
        this.endereco = endereco;
    }
}
