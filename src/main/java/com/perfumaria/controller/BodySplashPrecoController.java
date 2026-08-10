package com.perfumaria.controller;

import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoRequestDTO;
import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoResponseDTO;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.service.BodySplashPrecoService;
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
@RequestMapping("/body-splash")
@Tag(name = "Body Splash Preço")
public class BodySplashPrecoController {

    @Autowired
    private BodySplashPrecoService bodySplashPrecoService;

    @GetMapping
    @Operation(summary = "Listar todos os preços de body splash", description = "Retorna a tabela completa de precos de body splash para todos os produtos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de precos de body splash retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = BodySplashPrecoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<BodySplashPrecoResponseDTO>> listar() {
        return ResponseEntity.ok(bodySplashPrecoService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar preço de body splash por ID", description = "Busca o registro de preco de body splash pelo seu identificador unico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preco de body splash encontrado", content = @Content(schema = @Schema(implementation = BodySplashPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de body splash nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<BodySplashPrecoResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id) {
        return ResponseEntity.ok(bodySplashPrecoService.buscarPorId(id));
    }

    @GetMapping("/produto/{produtoId}")
    @Operation(summary = "Buscar preço de body splash por produto", description = "Retorna os precos de body splash associados a um produto especifico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preco de body splash do produto", content = @Content(schema = @Schema(implementation = BodySplashPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Produto nao possui preco de body splash", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<BodySplashPrecoResponseDTO> buscarPorProduto(
            @PathVariable @Parameter(description = "ID do produto", example = "1") Long produtoId) {
        return ResponseEntity.ok(bodySplashPrecoService.buscarPorProduto(produtoId));
    }

    @PostMapping
    @Operation(summary = "Criar preço de body splash para um produto", description = "Cadastra uma nova tabela de precos de body splash (10ml, 15ml, 20ml, 25ml, 30ml) para um produto.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Preco de body splash criado com sucesso", content = @Content(schema = @Schema(implementation = BodySplashPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Produto ja possui preco de body splash", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<BodySplashPrecoResponseDTO> criar(@Valid @RequestBody BodySplashPrecoRequestDTO request) {
        BodySplashPrecoResponseDTO criado = bodySplashPrecoService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar preço de body splash", description = "Atualiza os precos de body splash de um registro existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preco de body splash atualizado com sucesso", content = @Content(schema = @Schema(implementation = BodySplashPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de body splash nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Produto ja possui preco de body splash", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<BodySplashPrecoResponseDTO> atualizar(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id,
            @Valid @RequestBody BodySplashPrecoRequestDTO request) {
        return ResponseEntity.ok(bodySplashPrecoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover preço de body splash", description = "Remove um registro de preco de body splash pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Preco de body splash removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de body splash nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id) {
        bodySplashPrecoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
