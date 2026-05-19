package com.perfumaria.controller;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.organizacao.OrganizacaoRequestDTO;
import com.perfumaria.dto.organizacao.OrganizacaoResponseDTO;
import com.perfumaria.service.OrganizacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/organizacoes")
@Tag(name = "Organizações")
public class OrganizacaoController {

    @Autowired
    private OrganizacaoService organizacaoService;

    @GetMapping("/{id}")
    @Operation(summary = "Buscar organização por ID", description = "Busca uma organizacao especifica pelo seu identificador unico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Organizacao encontrada", content = @Content(schema = @Schema(implementation = OrganizacaoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Organizacao nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<OrganizacaoResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID da organizacao", example = "1") Long id) {
        return ResponseEntity.ok(organizacaoService.buscarPorId(id));
    }

    @PatchMapping("/{id}/limite")
    @Operation(summary = "Atualizar limite da organização", description = "Atualiza o parametro ideal (limite) de estoque de uma organizacao.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Limite atualizado com sucesso", content = @Content(schema = @Schema(implementation = OrganizacaoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Organizacao nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<OrganizacaoResponseDTO> atualizarLimite(
            @PathVariable @Parameter(description = "ID da organizacao", example = "1") Long id,
            @Valid @RequestBody OrganizacaoRequestDTO request) {
        return ResponseEntity.ok(organizacaoService.atualizarLimite(id, request));
    }
}
