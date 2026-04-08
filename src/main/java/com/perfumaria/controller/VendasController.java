package com.perfumaria.controller;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.venda.VendaRequestDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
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
@RequestMapping("/vendas")
@Tag(name = "Vendas")
public class VendasController {

    @GetMapping
    @Operation(summary = "Listar todas as vendas", description = "Retorna todas as vendas registradas no sistema, incluindo itens, valores e dados do cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de vendas retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = VendaResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<VendaResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar venda por ID", description = "Busca os detalhes completos de uma venda especifica pelo seu identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venda encontrada", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Venda nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<VendaResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID da venda", example = "1") Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Listar vendas de um cliente", description = "Retorna todas as vendas associadas a um cliente especifico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vendas do cliente", content = @Content(array = @ArraySchema(schema = @Schema(implementation = VendaResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<VendaResponseDTO>> listarPorCliente(
            @PathVariable @Parameter(description = "ID do cliente", example = "1") Long clienteId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Registrar nova venda", description = "Registra uma nova venda com os itens, forma de pagamento, tipo e desconto aplicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venda registrada com sucesso", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<VendaResponseDTO> criar(@RequestBody VendaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar venda", description = "Atualiza os dados de uma venda existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venda atualizada com sucesso", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Venda nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<VendaResponseDTO> atualizar(
            @PathVariable @Parameter(description = "ID da venda", example = "1") Long id,
            @RequestBody VendaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover venda", description = "Remove uma venda do sistema pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Venda removida com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Venda nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID da venda", example = "1") Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
