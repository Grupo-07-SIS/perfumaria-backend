package com.perfumaria.controller;

import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioResponseDTO;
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
@RequestMapping("/funcionarios")
@Tag(name = "Funcionarios")
public class FuncionariosController {

    @GetMapping
    @Operation(summary = "Listar todos os funcionarios")
    @ApiResponse(responseCode = "200", description = "Lista de funcionarios", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FuncionarioResponseDTO.class))))
    public ResponseEntity<List<FuncionarioResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar funcionario por ID")
    @ApiResponse(responseCode = "200", description = "Funcionario encontrado", content = @Content(schema = @Schema(implementation = FuncionarioResponseDTO.class)))
    public ResponseEntity<FuncionarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Criar novo funcionario")
    @ApiResponse(responseCode = "201", description = "Funcionario criado", content = @Content(schema = @Schema(implementation = FuncionarioResponseDTO.class)))
    public ResponseEntity<FuncionarioResponseDTO> criar(@RequestBody FuncionarioRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar funcionario")
    @ApiResponse(responseCode = "200", description = "Funcionario atualizado", content = @Content(schema = @Schema(implementation = FuncionarioResponseDTO.class)))
    public ResponseEntity<FuncionarioResponseDTO> atualizar(@PathVariable Long id, @RequestBody FuncionarioRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover funcionario")
    @ApiResponse(responseCode = "204", description = "Funcionario removido")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
