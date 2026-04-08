package com.perfumaria.controller;

import com.perfumaria.dto.venda.VendaRequestDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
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
@RequestMapping("/vendas")
@Tag(name = "Vendas")
public class VendasController {

    @GetMapping
    @Operation(summary = "Listar todas as vendas")
    @ApiResponse(responseCode = "200", description = "Lista de vendas", content = @Content(array = @ArraySchema(schema = @Schema(implementation = VendaResponseDTO.class))))
    public ResponseEntity<List<VendaResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar venda por ID")
    @ApiResponse(responseCode = "200", description = "Venda encontrada", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Venda não encontrada")
    public ResponseEntity<VendaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Listar vendas de um cliente")
    @ApiResponse(responseCode = "200", description = "Vendas do cliente", content = @Content(array = @ArraySchema(schema = @Schema(implementation = VendaResponseDTO.class))))
    public ResponseEntity<List<VendaResponseDTO>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Registrar nova venda")
    @ApiResponse(responseCode = "201", description = "Venda registrada", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class)))
    public ResponseEntity<VendaResponseDTO> criar(@RequestBody VendaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar venda")
    @ApiResponse(responseCode = "200", description = "Venda atualizada", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Venda não encontrada")
    public ResponseEntity<VendaResponseDTO> atualizar(@PathVariable Long id, @RequestBody VendaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover venda")
    @ApiResponse(responseCode = "204", description = "Venda removida")
    @ApiResponse(responseCode = "404", description = "Venda não encontrada")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
