package com.perfumaria.controller;

import com.perfumaria.dto.auth.AuthTokenResponseDTO;
import com.perfumaria.dto.auth.AlterarEmailRequestDTO;
import com.perfumaria.dto.auth.AlterarSenhaRequestDTO;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Value("${jwt.validity}")
    private long jwtValidity;

    @Value("${cookie.secure:false}")
    private boolean cookieSecure;

    @PostMapping("/login")
    @Operation(summary = "Login do usuario", description = "Autentica o usuario com email e senha e retorna um token JWT para uso nas demais requisicoes.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado", content = @Content(schema = @Schema(implementation = AuthTokenResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Requisicao invalida", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Credenciais incorretas", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<AuthTokenResponseDTO> login(@RequestBody @Valid LoginRequestDTO request, HttpServletResponse response) {
        AuthTokenResponseDTO authResponse = authService.login(request);
        adicionarCookieDeAutenticacao(response, authResponse);
        return ResponseEntity.ok(authResponse);
    }

    @PatchMapping("/alterar-senha")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Alterar senha da conta autenticada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Senha alterada e sessão renovada", content = @Content(schema = @Schema(implementation = AuthTokenResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Nova senha inválida", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Senha atual incorreta ou usuário não autenticado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<AuthTokenResponseDTO> alterarSenha(
            @RequestBody @Valid AlterarSenhaRequestDTO request,
            Authentication authentication,
            HttpServletResponse response) {
        AuthTokenResponseDTO authResponse = authService.alterarSenha(authentication.getName(), request);
        adicionarCookieDeAutenticacao(response, authResponse);
        return ResponseEntity.ok(authResponse);
    }

    @PatchMapping("/alterar-email")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Alterar e-mail da conta autenticada")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "E-mail alterado e sessão renovada", content = @Content(schema = @Schema(implementation = AuthTokenResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Novo e-mail inválido", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Senha atual incorreta ou usuário não autenticado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<AuthTokenResponseDTO> alterarEmail(
            @RequestBody @Valid AlterarEmailRequestDTO request,
            Authentication authentication,
            HttpServletResponse response) {
        AuthTokenResponseDTO authResponse = authService.alterarEmail(authentication.getName(), request);
        adicionarCookieDeAutenticacao(response, authResponse);
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout do usuario", description = "Invalida o token JWT do usuario autenticado, encerrando a sessao.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Logout realizado"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("authToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ResponseEntity.noContent().build();
    }

    private void adicionarCookieDeAutenticacao(HttpServletResponse response, AuthTokenResponseDTO authResponse) {
        Cookie cookie = new Cookie("authToken", authResponse.getAccessToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge((int) jwtValidity);
        response.addCookie(cookie);
    }
}
