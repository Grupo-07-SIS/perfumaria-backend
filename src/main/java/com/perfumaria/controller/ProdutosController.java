package com.perfumaria.controller;

import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/produtos")
@Tag(name = "Produtos")
public class ProdutosController {

    @GetMapping
    @Operation(summary = "Listar todos os produtos")
    @ApiResponse(responseCode = "200", description = "Lista de produtos", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class))))
    public ResponseEntity<List<ProdutoResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar produto por ID")
    @ApiResponse(responseCode = "200", description = "Produto encontrado", content = @Content(schema = @Schema(implementation = ProdutoResponseDTO.class)))
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Criar novo produto")
    @ApiResponse(responseCode = "201", description = "Produto criado", content = @Content(schema = @Schema(implementation = ProdutoResponseDTO.class)))
    public ResponseEntity<ProdutoResponseDTO> criar(@RequestBody ProdutoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar produto")
    @ApiResponse(responseCode = "200", description = "Produto atualizado", content = @Content(schema = @Schema(implementation = ProdutoResponseDTO.class)))
    public ResponseEntity<ProdutoResponseDTO> atualizar(@PathVariable Long id, @RequestBody ProdutoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover produto")
    @ApiResponse(responseCode = "204", description = "Produto removido")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/busca")
    @Operation(summary = "Buscar produtos por nome")
    @ApiResponse(responseCode = "200", description = "Lista filtrada", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class))))
    public ResponseEntity<List<ProdutoResponseDTO>> buscarPorNome(@RequestParam @Parameter(description = "Nome do produto") String nome) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/categoria/{categoriaId}")
    @Operation(summary = "Filtrar produtos por categoria")
    @ApiResponse(responseCode = "200", description = "Lista por categoria", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class))))
    public ResponseEntity<List<ProdutoResponseDTO>> buscarPorCategoria(@PathVariable Long categoriaId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
