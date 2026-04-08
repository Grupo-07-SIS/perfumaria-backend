package com.perfumaria.controller;

import com.perfumaria.dto.pagamento.PagamentoRequestDTO;
import com.perfumaria.dto.pagamento.PagamentoResponseDTO;
import com.perfumaria.dto.pagamento.PagamentoStatusResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pagamentos")
@Tag(name = "Pagamentos")
public class PagamentosController {

    @PostMapping
    @Operation(summary = "Processar pagamento")
    @ApiResponse(responseCode = "201", description = "Pagamento processado", content = @Content(schema = @Schema(implementation = PagamentoResponseDTO.class)))
    public ResponseEntity<PagamentoResponseDTO> processar(@RequestBody PagamentoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/{pedidoId}")
    @Operation(summary = "Consultar status do pagamento")
    @ApiResponse(responseCode = "200", description = "Status do pagamento", content = @Content(schema = @Schema(implementation = PagamentoStatusResponseDTO.class)))
    public ResponseEntity<PagamentoStatusResponseDTO> consultarStatus(@PathVariable Long pedidoId) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
