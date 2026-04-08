package com.perfumaria.controller;

import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorResponseDTO;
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
@RequestMapping("/fornecedores")
@Tag(name = "Fornecedores")
public class FornecedoresController {

    @GetMapping
    @Operation(summary = "Listar todos os fornecedores")
    @ApiResponse(responseCode = "200", description = "Lista de fornecedores", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FornecedorResponseDTO.class))))
    public ResponseEntity<List<FornecedorResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar fornecedor por ID")
    @ApiResponse(responseCode = "200", description = "Fornecedor encontrado", content = @Content(schema = @Schema(implementation = FornecedorResponseDTO.class)))
    public ResponseEntity<FornecedorResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Criar novo fornecedor")
    @ApiResponse(responseCode = "201", description = "Fornecedor criado", content = @Content(schema = @Schema(implementation = FornecedorResponseDTO.class)))
    public ResponseEntity<FornecedorResponseDTO> criar(@RequestBody FornecedorRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar fornecedor")
    @ApiResponse(responseCode = "200", description = "Fornecedor atualizado", content = @Content(schema = @Schema(implementation = FornecedorResponseDTO.class)))
    public ResponseEntity<FornecedorResponseDTO> atualizar(@PathVariable Long id, @RequestBody FornecedorRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover fornecedor")
    @ApiResponse(responseCode = "204", description = "Fornecedor removido")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
