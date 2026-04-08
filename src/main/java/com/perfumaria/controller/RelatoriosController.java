package com.perfumaria.controller;

import com.perfumaria.dto.relatorio.RelatorioClientesDTO;
import com.perfumaria.dto.relatorio.RelatorioEstoqueDTO;
import com.perfumaria.dto.relatorio.RelatorioFinanceiroDTO;
import com.perfumaria.dto.relatorio.RelatorioVendasDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "Relatórios")
public class RelatoriosController {

    @GetMapping("/vendas")
    @Operation(summary = "Relatório de vendas do período")
    @ApiResponse(responseCode = "200", description = "Relatório gerado", content = @Content(schema = @Schema(implementation = RelatorioVendasDTO.class)))
    public ResponseEntity<RelatorioVendasDTO> relatorioVendas(
            @RequestParam @Parameter(description = "Data início (yyyy-MM-dd)") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)") String dataFim) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/estoque")
    @Operation(summary = "Relatório de estoque")
    @ApiResponse(responseCode = "200", description = "Relatório gerado", content = @Content(schema = @Schema(implementation = RelatorioEstoqueDTO.class)))
    public ResponseEntity<RelatorioEstoqueDTO> relatorioEstoque() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/clientes")
    @Operation(summary = "Relatório de clientes do período")
    @ApiResponse(responseCode = "200", description = "Relatório gerado", content = @Content(schema = @Schema(implementation = RelatorioClientesDTO.class)))
    public ResponseEntity<RelatorioClientesDTO> relatorioClientes(
            @RequestParam @Parameter(description = "Data início (yyyy-MM-dd)") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)") String dataFim) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/financeiro")
    @Operation(summary = "Relatório financeiro do período")
    @ApiResponse(responseCode = "200", description = "Relatório gerado", content = @Content(schema = @Schema(implementation = RelatorioFinanceiroDTO.class)))
    public ResponseEntity<RelatorioFinanceiroDTO> relatorioFinanceiro(
            @RequestParam @Parameter(description = "Data início (yyyy-MM-dd)") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)") String dataFim) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
