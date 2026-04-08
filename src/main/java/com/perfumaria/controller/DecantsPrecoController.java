package com.perfumaria.controller;

import com.perfumaria.dto.decantspreco.DecantsPrecoRequestDTO;
import com.perfumaria.dto.decantspreco.DecantsPrecoResponseDTO;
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
@RequestMapping("/decants")
@Tag(name = "Decants Preço")
public class DecantsPrecoController {

    @GetMapping
    @Operation(summary = "Listar todos os preços de decants")
    @ApiResponse(responseCode = "200", description = "Lista de preços de decants", content = @Content(array = @ArraySchema(schema = @Schema(implementation = DecantsPrecoResponseDTO.class))))
    public ResponseEntity<List<DecantsPrecoResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar preço de decant por ID")
    @ApiResponse(responseCode = "200", description = "Preço de decant encontrado", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Preço de decant não encontrado")
    public ResponseEntity<DecantsPrecoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/produto/{produtoId}")
    @Operation(summary = "Buscar preço de decant por produto")
    @ApiResponse(responseCode = "200", description = "Preço de decant do produto", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Produto não possui preço de decant")
    public ResponseEntity<DecantsPrecoResponseDTO> buscarPorProduto(@PathVariable Long produtoId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Criar preço de decant para um produto")
    @ApiResponse(responseCode = "201", description = "Preço de decant criado", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class)))
    @ApiResponse(responseCode = "409", description = "Produto já possui preço de decant")
    public ResponseEntity<DecantsPrecoResponseDTO> criar(@RequestBody DecantsPrecoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar preço de decant")
    @ApiResponse(responseCode = "200", description = "Preço de decant atualizado", content = @Content(schema = @Schema(implementation = DecantsPrecoResponseDTO.class)))
    @ApiResponse(responseCode = "404", description = "Preço de decant não encontrado")
    public ResponseEntity<DecantsPrecoResponseDTO> atualizar(@PathVariable Long id, @RequestBody DecantsPrecoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover preço de decant")
    @ApiResponse(responseCode = "204", description = "Preço de decant removido")
    @ApiResponse(responseCode = "404", description = "Preço de decant não encontrado")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
