package com.perfumaria.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Payload de login")
public class LoginRequestDTO {

    @Schema(description = "Email do usuário", example = "admin@perfumaria.com")
    private String email;

    @Schema(description = "Senha do usuário", example = "admin123")
    private String senha;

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
}
