package com.perfumaria.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Payload de login")
public class LoginRequestDTO {

    private String email;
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
