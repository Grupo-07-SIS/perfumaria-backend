package com.perfumaria.controller;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorResponseDTO;
import com.perfumaria.service.FornecedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fornecedores")
@Tag(name = "Fornecedores")
public class FornecedoresController {

    @Autowired
    private FornecedorService fornecedorService;

    @GetMapping
        @Operation(summary = "Listar fornecedores", description = "Retorna os fornecedores cadastrados e permite busca parcial por nome.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de fornecedores retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FornecedorResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        public ResponseEntity<List<FornecedorResponseDTO>> listar(
                        @RequestParam(required = false)
                        @Parameter(description = "Nome do fornecedor para busca parcial", example = "Natura") String nome,
                        @RequestParam(required = false) String busca) {
                return ResponseEntity.ok(busca == null
                                ? fornecedorService.listar(nome)
                                : fornecedorService.listar(nome, busca));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar fornecedor por ID", description = "Busca um fornecedor especifico pelo seu identificador unico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fornecedor encontrado", content = @Content(schema = @Schema(implementation = FornecedorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Fornecedor nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<FornecedorResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID do fornecedor", example = "1") Long id) {
        return ResponseEntity.ok(fornecedorService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar novo fornecedor", description = "Cadastra um novo fornecedor no sistema com seus dados e endereco.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Fornecedor criado com sucesso", content = @Content(schema = @Schema(implementation = FornecedorResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Email do fornecedor ja cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<FornecedorResponseDTO> criar(@Valid @RequestBody FornecedorRequestDTO request) {
        FornecedorResponseDTO criado = fornecedorService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar fornecedor", description = "Atualiza os dados de um fornecedor existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fornecedor atualizado com sucesso", content = @Content(schema = @Schema(implementation = FornecedorResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Fornecedor nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Email do fornecedor ja cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<FornecedorResponseDTO> atualizar(
            @PathVariable @Parameter(description = "ID do fornecedor", example = "1") Long id,
            @Valid @RequestBody FornecedorRequestDTO request) {
        return ResponseEntity.ok(fornecedorService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover fornecedor", description = "Remove um fornecedor do sistema pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Fornecedor removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Fornecedor nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID do fornecedor", example = "1") Long id) {
        fornecedorService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
