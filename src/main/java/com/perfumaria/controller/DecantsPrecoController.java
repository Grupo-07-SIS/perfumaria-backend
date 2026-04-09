package com.perfumaria.controller;

import com.perfumaria.dto.decantspreco.DecantsPrecoRequestDTO;
import com.perfumaria.dto.decantspreco.DecantsPrecoResponseDTO;
import com.perfumaria.dto.error.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/decants")
@Tag(name = "Decants Preço")
public class DecantsPrecoController {

    @GetMapping
    @Operation(summary = "Listar todos os preços de decants", description = "Retorna a tabela completa de precos de decants para todos os produtos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de precos de decants retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = DecantsPrecoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<DecantsPrecoResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar preço de decant por ID", description = "Busca o registro de preco de decant pelo seu identificador unico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preco de decant encontrado", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de decant nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<DecantsPrecoResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/produto/{produtoId}")
    @Operation(summary = "Buscar preço de decant por produto", description = "Retorna os precos de decant associados a um produto especifico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preco de decant do produto", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Produto nao possui preco de decant", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<DecantsPrecoResponseDTO> buscarPorProduto(
            @PathVariable @Parameter(description = "ID do produto", example = "1") Long produtoId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Criar preço de decant para um produto", description = "Cadastra uma nova tabela de precos de decant (2ml, 3ml, 5ml, 10ml) para um produto.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Preco de decant criado com sucesso", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Produto ja possui preco de decant", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<DecantsPrecoResponseDTO> criar(@RequestBody DecantsPrecoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar preço de decant", description = "Atualiza os precos de decant de um registro existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preco de decant atualizado com sucesso", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de decant nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Produto ja possui preco de decant", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<DecantsPrecoResponseDTO> atualizar(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id,
            @RequestBody DecantsPrecoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover preço de decant", description = "Remove um registro de preco de decant pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Preco de decant removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de decant nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
