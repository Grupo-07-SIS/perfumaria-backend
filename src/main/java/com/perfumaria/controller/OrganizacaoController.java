package com.perfumaria.controller;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.organizacao.OrganizacaoRequestDTO;
import com.perfumaria.dto.organizacao.OrganizacaoResponseDTO;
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
@RequestMapping("/organizacoes")
@Tag(name = "Organizações")
public class OrganizacaoController {

    @GetMapping
    @Operation(summary = "Listar todas as organizações", description = "Retorna todas as organizacoes cadastradas no sistema.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de organizacoes retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = OrganizacaoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<OrganizacaoResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar organização por ID", description = "Busca uma organizacao especifica pelo seu identificador unico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Organizacao encontrada", content = @Content(schema = @Schema(implementation = OrganizacaoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Organizacao nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<OrganizacaoResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID da organizacao", example = "1") Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Criar nova organização", description = "Cadastra uma nova organizacao no sistema com nome e parametro ideal de estoque.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Organizacao criada com sucesso", content = @Content(schema = @Schema(implementation = OrganizacaoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Nome da organizacao ja existe", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<OrganizacaoResponseDTO> criar(@RequestBody OrganizacaoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar organização", description = "Atualiza os dados de uma organizacao existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Organizacao atualizada com sucesso", content = @Content(schema = @Schema(implementation = OrganizacaoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Organizacao nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Nome da organizacao ja existe", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<OrganizacaoResponseDTO> atualizar(
            @PathVariable @Parameter(description = "ID da organizacao", example = "1") Long id,
            @RequestBody OrganizacaoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover organização", description = "Remove uma organizacao do sistema pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Organizacao removida com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Organizacao nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID da organizacao", example = "1") Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
