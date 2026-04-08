package com.perfumaria.controller;

import com.perfumaria.dto.pedido.AtualizarStatusPedidoRequestDTO;
import com.perfumaria.dto.pedido.FinalizarPedidoRequestDTO;
import com.perfumaria.dto.pedido.PedidoResponseDTO;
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
@RequestMapping("/pedidos")
@Tag(name = "Pedidos")
public class PedidosController {

    @GetMapping
    @Operation(summary = "Listar pedidos do usuario logado")
    @ApiResponse(responseCode = "200", description = "Lista de pedidos", content = @Content(array = @ArraySchema(schema = @Schema(implementation = PedidoResponseDTO.class))))
    public ResponseEntity<List<PedidoResponseDTO>> listarDoUsuario() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID")
    @ApiResponse(responseCode = "200", description = "Pedido encontrado", content = @Content(schema = @Schema(implementation = PedidoResponseDTO.class)))
    public ResponseEntity<PedidoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Criar novo pedido (finalizar compra)")
    @ApiResponse(responseCode = "201", description = "Pedido criado", content = @Content(schema = @Schema(implementation = PedidoResponseDTO.class)))
    public ResponseEntity<PedidoResponseDTO> criar(@RequestBody FinalizarPedidoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Atualizar status do pedido")
    @ApiResponse(responseCode = "200", description = "Status atualizado", content = @Content(schema = @Schema(implementation = PedidoResponseDTO.class)))
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(@PathVariable Long id, @RequestBody AtualizarStatusPedidoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/todos")
    @Operation(summary = "Listar todos os pedidos (admin)")
    @ApiResponse(responseCode = "200", description = "Lista completa", content = @Content(array = @ArraySchema(schema = @Schema(implementation = PedidoResponseDTO.class))))
    public ResponseEntity<List<PedidoResponseDTO>> listarTodos() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
