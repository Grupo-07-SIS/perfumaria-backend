package com.perfumaria.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para alterar o e-mail da conta autenticada")
public class AlterarEmailRequestDTO {

    @NotBlank(message = "Informe a senha atual")
    @Size(max = 100, message = "A senha atual deve ter no máximo 100 caracteres")
    private String senhaAtual;

    @NotBlank(message = "Informe o novo e-mail")
    @Email(message = "Informe um e-mail válido")
    @Size(max = 45, message = "O e-mail deve ter no máximo 45 caracteres")
    private String novoEmail;

    public String getSenhaAtual() {
        return senhaAtual;
    }

    public void setSenhaAtual(String senhaAtual) {
        this.senhaAtual = senhaAtual;
    }

    public String getNovoEmail() {
        return novoEmail;
    }

    public void setNovoEmail(String novoEmail) {
        this.novoEmail = novoEmail;
    }
}