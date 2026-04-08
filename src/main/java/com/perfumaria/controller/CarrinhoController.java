package com.perfumaria.controller;

import com.perfumaria.dto.AtualizarCarrinhoItemRequestDTO;
import com.perfumaria.dto.CarrinhoItemRequestDTO;
import com.perfumaria.dto.CarrinhoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/carrinho")
@Tag(name = "Carrinho")
public class CarrinhoController {

    @GetMapping
    @Operation(summary = "Obter carrinho do usuario logado")
    @ApiResponse(responseCode = "200", description = "Carrinho encontrado", content = @Content(schema = @Schema(implementation = CarrinhoResponseDTO.class)))
    public ResponseEntity<CarrinhoResponseDTO> obterCarrinho() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping("/itens")
    @Operation(summary = "Adicionar item ao carrinho")
    @ApiResponse(responseCode = "200", description = "Item adicionado", content = @Content(schema = @Schema(implementation = CarrinhoResponseDTO.class)))
    public ResponseEntity<CarrinhoResponseDTO> adicionarItem(@RequestBody CarrinhoItemRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/itens/{itemId}")
    @Operation(summary = "Atualizar quantidade do item")
    @ApiResponse(responseCode = "200", description = "Item atualizado", content = @Content(schema = @Schema(implementation = CarrinhoResponseDTO.class)))
    public ResponseEntity<CarrinhoResponseDTO> atualizarItem(@PathVariable Long itemId, @RequestBody AtualizarCarrinhoItemRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/itens/{itemId}")
    @Operation(summary = "Remover item do carrinho")
    @ApiResponse(responseCode = "204", description = "Item removido")
    public ResponseEntity<Void> removerItem(@PathVariable Long itemId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping
    @Operation(summary = "Limpar carrinho")
    @ApiResponse(responseCode = "204", description = "Carrinho limpo")
    public ResponseEntity<Void> limparCarrinho() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
