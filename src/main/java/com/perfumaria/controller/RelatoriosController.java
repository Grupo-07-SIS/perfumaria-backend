package com.perfumaria.controller;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.relatorio.RelatorioClientesDTO;
import com.perfumaria.dto.relatorio.RelatorioEstoqueDTO;
import com.perfumaria.dto.relatorio.RelatorioFinanceiroDTO;
import com.perfumaria.dto.relatorio.RelatorioVendasDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "Relatórios")
public class RelatoriosController {

    @GetMapping("/vendas")
    @Operation(summary = "Relatório de vendas do período", description = "Gera um relatorio consolidado de vendas com quantidade, faturamento, ticket medio e produtos mais vendidos no periodo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Relatorio de vendas gerado com sucesso", content = @Content(schema = @Schema(implementation = RelatorioVendasDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<RelatorioVendasDTO> relatorioVendas(
            @RequestParam @Parameter(description = "Data inicio (yyyy-MM-dd)", example = "2026-01-01") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)", example = "2026-03-31") String dataFim) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/estoque")
    @Operation(summary = "Relatório de estoque", description = "Gera um relatorio de estoque com produtos em nivel critico, produtos sem movimentacao e quantidade total em estoque.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Relatorio de estoque gerado com sucesso", content = @Content(schema = @Schema(implementation = RelatorioEstoqueDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<RelatorioEstoqueDTO> relatorioEstoque() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/clientes")
    @Operation(summary = "Relatório de clientes do período", description = "Gera um relatorio com novos clientes, clientes ativos e frequencia media de compras no periodo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Relatorio de clientes gerado com sucesso", content = @Content(schema = @Schema(implementation = RelatorioClientesDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<RelatorioClientesDTO> relatorioClientes(
            @RequestParam @Parameter(description = "Data inicio (yyyy-MM-dd)", example = "2026-01-01") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)", example = "2026-03-31") String dataFim) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/financeiro")
    @Operation(summary = "Relatório financeiro do período", description = "Gera um relatorio financeiro com receita total, custo total e margem de lucro no periodo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Relatorio financeiro gerado com sucesso", content = @Content(schema = @Schema(implementation = RelatorioFinanceiroDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<RelatorioFinanceiroDTO> relatorioFinanceiro(
            @RequestParam @Parameter(description = "Data inicio (yyyy-MM-dd)", example = "2026-01-01") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)", example = "2026-03-31") String dataFim) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
