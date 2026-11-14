package com.perfumaria.controller;

import com.perfumaria.dto.auth.UsuarioResumoDTO;
import com.perfumaria.dto.seguranca.*;
import com.perfumaria.service.PerguntasSegurancaService;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/usuarios/me/perguntas-seguranca")
public class PerguntasSegurancaController {
    private final PerguntasSegurancaService service;
    public PerguntasSegurancaController(PerguntasSegurancaService service) { this.service = service; }
    @GetMapping("/status")
    public ResponseEntity<PerguntasSegurancaStatus> status(@AuthenticationPrincipal UsuarioResumoDTO usuario) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.status(usuario.getId()));
    }
    @GetMapping
    public ResponseEntity<List<PerguntaSegurancaResponse>> listar(@AuthenticationPrincipal UsuarioResumoDTO usuario) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.listar(usuario.getId()));
    }
    @PutMapping
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Três pares salvos atomicamente")
    public ResponseEntity<Void> substituir(@AuthenticationPrincipal UsuarioResumoDTO usuario, @RequestBody PerguntasSegurancaRequest request) {
        service.substituir(usuario.getId(), request);
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }
}