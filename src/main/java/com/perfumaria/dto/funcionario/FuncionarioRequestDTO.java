package com.perfumaria.dto.funcionario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;

@Schema(description = "Dados para cadastro ou atualização de funcionário")
public class FuncionarioRequestDTO {

    public interface Criacao extends Default {
    }

    @NotBlank(message = "nome é obrigatório")
    @Size(max = 100, message = "nome deve ter no máximo 100 caracteres")
    @Schema(description = "Nome completo do funcionário", example = "Carlos Souza")
    private String nome;

    @NotBlank(message = "email é obrigatório")
    @Email(message = "email com formato inválido")
    @Size(max = 100, message = "email deve ter no máximo 100 caracteres")
    @Schema(description = "Email do funcionário", example = "carlos@perfumaria.com")
    private String email;

    @NotBlank(message = "senha é obrigatória", groups = Criacao.class)
    @Size(min = 6, max = 100, message = "senha deve ter entre 6 e 100 caracteres")
    @Schema(description = "Senha de acesso", example = "senha123")
    private String senha;

    @NotNull(message = "fkTipoUsuario é obrigatório")
    @Schema(description = "ID do tipo de usuário", example = "1")
    private Long fkTipoUsuario;

    @NotNull(message = "fkOrganizacao é obrigatório", groups = Criacao.class)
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
