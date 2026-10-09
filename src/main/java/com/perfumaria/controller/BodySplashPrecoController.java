package com.perfumaria.controller;

import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoRequestDTO;
import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoResponseDTO;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.service.BodySplashPrecoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/body-splash")
@Tag(name = "Body Splash Preço")
public class BodySplashPrecoController {

    @Autowired
    private BodySplashPrecoService bodySplashPrecoService;

    @GetMapping
    @Operation(summary = "Listar precos ativos de body splash", description = "Retorna apenas precos ativos vinculados a produtos ativos, com filtros aplicados antes da paginacao.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagina de precos de body splash retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        public ResponseEntity<Page<BodySplashPrecoResponseDTO>> listar(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(required = false) Long produtoId,
                        @RequestParam(required = false) String busca) {
                return ResponseEntity.ok(bodySplashPrecoService.listar(page, size, produtoId, busca));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar preço de body splash por ID", description = "Busca um preco ativo vinculado a um produto ativo. Registros inativos retornam 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preco de body splash encontrado", content = @Content(schema = @Schema(implementation = BodySplashPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de body splash nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<BodySplashPrecoResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id) {
        return ResponseEntity.ok(bodySplashPrecoService.buscarPorId(id));
    }

        @PreAuthorize("hasRole('ADMIN')")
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

        @PreAuthorize("hasRole('ADMIN')")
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

        @PreAuthorize("hasRole('ADMIN')")
        @DeleteMapping("/{id}")
    @Operation(summary = "Inativar preco de body splash", description = "Inativa definitivamente o registro, preservando precos e vinculo com o produto. Nao permite reativacao nem reutilizacao em outro produto.")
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
