package com.perfumaria.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de autenticação retornado após login")
public class AuthTokenResponseDTO {

    @Schema(description = "Token JWT de acesso", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String accessToken;

    @Schema(description = "Tipo do token", example = "Bearer")
    private String tokenType;

    @Schema(description = "Tempo de expiração em segundos", example = "3600")
    private Long expiresIn;

    @Schema(description = "Dados resumidos do usuário autenticado")
    private UsuarioResumoDTO usuario;

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UsuarioResumoDTO getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioResumoDTO usuario) {
        this.usuario = usuario;
    }
}
