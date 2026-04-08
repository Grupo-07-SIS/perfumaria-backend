package com.perfumaria.controller;

import com.perfumaria.dto.organizacao.OrganizacaoRequestDTO;
import com.perfumaria.dto.organizacao.OrganizacaoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/organizacoes")
@Tag(name = "Organizações")
public class OrganizacaoController {

    @GetMapping
    @Operation(summary = "Listar todas as organizações")
    @ApiResponse(responseCode = "200", description = "Lista de organizações", content = @Content(array = @ArraySchema(schema = @Schema(implementation = OrganizacaoResponseDTO.class))))
    public ResponseEntity<List<OrganizacaoResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar organização por ID")
    @ApiResponse(responseCode = "200", description = "Organização encontrada", content = @Content(schema = @Schema(implementation = OrganizacaoResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Organização não encontrada")
    public ResponseEntity<OrganizacaoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Criar nova organização")
    @ApiResponse(responseCode = "201", description = "Organização criada", content = @Content(schema = @Schema(implementation = OrganizacaoResponseDTO.class)))
    public ResponseEntity<OrganizacaoResponseDTO> criar(@RequestBody OrganizacaoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar organização")
    @ApiResponse(responseCode = "200", description = "Organização atualizada", content = @Content(schema = @Schema(implementation = OrganizacaoResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Organização não encontrada")
    public ResponseEntity<OrganizacaoResponseDTO> atualizar(@PathVariable Long id, @RequestBody OrganizacaoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover organização")
    @ApiResponse(responseCode = "204", description = "Organização removida")
    @ApiResponse(responseCode = "404", description = "Organização não encontrada")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
