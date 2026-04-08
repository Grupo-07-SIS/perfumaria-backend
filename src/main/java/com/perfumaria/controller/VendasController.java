package com.perfumaria.controller;

import com.perfumaria.dto.venda.AtualizarItensVendaRequestDTO;
import com.perfumaria.dto.venda.ItensVendaRequestDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/vendas")
@Tag(name = "Vendas")
public class VendasController {

    @GetMapping
    @Operation(summary = "Obter venda do usuario logado")
    @ApiResponse(responseCode = "200", description = "Venda encontrada", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class)))
    public ResponseEntity<VendaResponseDTO> obterVenda() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/itens")
    @Operation(summary = "Adicionar item à venda")
    @ApiResponse(responseCode = "200", description = "Item adicionado", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class)))
    public ResponseEntity<VendaResponseDTO> adicionarItem(@RequestBody ItensVendaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/itens/{itemId}")
    @Operation(summary = "Atualizar quantidade do item")
    @ApiResponse(responseCode = "200", description = "Item atualizado", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class)))
    public ResponseEntity<VendaResponseDTO> atualizarItem(@PathVariable Long itemId, @RequestBody AtualizarItensVendaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/itens/{itemId}")
    @Operation(summary = "Remover item da venda")
    @ApiResponse(responseCode = "204", description = "Item removido")
    public ResponseEntity<Void> removerItem(@PathVariable Long itemId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping
    @Operation(summary = "Limpar venda")
    @ApiResponse(responseCode = "204", description = "Venda limpa")
    public ResponseEntity<Void> limparVenda() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
