package com.perfumaria.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para alterar a senha da conta autenticada")
public class AlterarSenhaRequestDTO {

    @NotBlank(message = "Informe a senha atual")
    @Size(max = 100, message = "A senha atual deve ter no máximo 100 caracteres")
    private String senhaAtual;

    @NotBlank(message = "Informe a nova senha")
    @Size(min = 6, max = 100, message = "A nova senha deve ter entre 6 e 100 caracteres")
    private String novaSenha;

    public String getSenhaAtual() {
        return senhaAtual;
    }

    public void setSenhaAtual(String senhaAtual) {
        this.senhaAtual = senhaAtual;
    }

    public String getNovaSenha() {
        return novaSenha;
    }

    public void setNovaSenha(String novaSenha) {
        this.novaSenha = novaSenha;
    }
}