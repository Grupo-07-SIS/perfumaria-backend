package com.perfumaria.controller;

import com.perfumaria.dto.decantspreco.DecantsPrecoRequestDTO;
import com.perfumaria.dto.decantspreco.DecantsPrecoResponseDTO;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.service.DecantsPrecoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/decants")
@Tag(name = "Decants Preço")
public class DecantsPrecoController {

        @Autowired
        private DecantsPrecoService decantsPrecoService;

    @GetMapping
    @Operation(summary = "Listar precos ativos de decants", description = "Retorna apenas precos ativos vinculados a perfumes ativos, com filtros aplicados antes da paginacao.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagina de precos de decants retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        public ResponseEntity<Page<DecantsPrecoResponseDTO>> listar(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(required = false) Long perfumeId,
                        @RequestParam(required = false) String busca) {
                return ResponseEntity.ok(decantsPrecoService.listar(page, size, perfumeId, busca));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar preço de decant por ID", description = "Busca um preco ativo vinculado a um perfume ativo. Registros inativos retornam 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preco de decant encontrado", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de decant nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<DecantsPrecoResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id) {
        return ResponseEntity.ok(decantsPrecoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar preço de decant para um produto", description = "Cadastra uma nova tabela de precos de decant (2ml, 3ml, 5ml, 10ml) para um produto.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Preco de decant criado com sucesso", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Produto ja possui preco de decant", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<DecantsPrecoResponseDTO> criar(@Valid @RequestBody DecantsPrecoRequestDTO request) {
                return ResponseEntity.status(HttpStatus.CREATED).body(decantsPrecoService.criar(request));
    }

        @PreAuthorize("hasRole('ADMIN')")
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
                        @Valid @RequestBody DecantsPrecoRequestDTO request) {
                
                return ResponseEntity.ok(decantsPrecoService.atualizar(id, request));
    }

        @PreAuthorize("hasRole('ADMIN')")
        @DeleteMapping("/{id}")
    @Operation(summary = "Inativar preco de decant", description = "Inativa definitivamente o registro, preservando precos e vinculo com o perfume. Nao permite reativacao nem reutilizacao em outro produto.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Preco de decant removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Preco de decant nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID do registro de preco", example = "1") Long id) {
        decantsPrecoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
