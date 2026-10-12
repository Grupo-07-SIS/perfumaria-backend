package com.perfumaria.dto.funcionario;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Funcionário retornado pela API")
public class FuncionarioResponseDTO {

    @Schema(description = "ID do funcionário", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Nome do funcionário", example = "Carlos Souza")
    private String nome;

    @Schema(description = "Email do funcionário", example = "carlos@perfumaria.com")
    private String email;

    @Schema(description = "ID do tipo de usuário", example = "1")
    private Long fkTipoUsuario;

    @Schema(description = "Nome da função do usuário", example = "Vendedor")
    private String tipoUsuarioNome;

    @Schema(description = "Indica o administrador dono da organizacao, protegido contra exclusao")
    private boolean donoOrganizacao;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public Long getFkTipoUsuario() {
        return fkTipoUsuario;
    }

    public void setFkTipoUsuario(Long fkTipoUsuario) {
        this.fkTipoUsuario = fkTipoUsuario;
    }

    public String getTipoUsuarioNome() {
        return tipoUsuarioNome;
    }

    public void setTipoUsuarioNome(String tipoUsuarioNome) {
        this.tipoUsuarioNome = tipoUsuarioNome;
    }

    public boolean isDonoOrganizacao() { return donoOrganizacao; }

    public void setDonoOrganizacao(boolean donoOrganizacao) { this.donoOrganizacao = donoOrganizacao; }
}
