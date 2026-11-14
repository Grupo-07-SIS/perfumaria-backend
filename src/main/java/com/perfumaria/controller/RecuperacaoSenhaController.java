package com.perfumaria.controller;

import com.perfumaria.dto.recuperacaosenha.*;
import com.perfumaria.service.RecuperacaoSenhaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/auth/recuperacao-senha")
public class RecuperacaoSenhaController {
    private final RecuperacaoSenhaService service;
    public RecuperacaoSenhaController(RecuperacaoSenhaService service) { this.service = service; }
    @PostMapping("/iniciar")
    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    public ResponseEntity<DesafioRecuperacaoResponse> iniciar(@RequestBody @Valid IniciarRecuperacaoRequest request, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.iniciar(request.email(), http.getRemoteAddr()));
    }
    @PostMapping("/verificar")
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "recoveryToken")
    public ResponseEntity<AutorizacaoRecuperacaoResponse> verificar(@RequestHeader(value = "X-Recuperacao-Token", required = false) String token,
            @RequestBody VerificarRecuperacaoRequest request, HttpServletRequest http) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.verificar(token, request, http.getRemoteAddr()));
    }
    @PostMapping("/redefinir")
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "recoveryToken")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Senha redefinida; novo login obrigatório")
    public ResponseEntity<Void> redefinir(@RequestHeader(value = "X-Recuperacao-Token", required = false) String token,
            @RequestBody RedefinirSenhaRequest request, HttpServletRequest http) {
        service.redefinir(token, request, http.getRemoteAddr());
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }
}