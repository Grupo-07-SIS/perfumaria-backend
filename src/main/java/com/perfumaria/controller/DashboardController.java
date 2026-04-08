package com.perfumaria.controller;

import com.perfumaria.dto.dashboard.*;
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
@RequestMapping("/dashboard")
@Tag(name = "Dashboard")
public class DashboardController {

    @GetMapping("/kpis")
    @Operation(summary = "KPIs consolidados do período")
    @ApiResponse(responseCode = "200", description = "KPIs calculados", content = @Content(schema = @Schema(implementation = DashboardKpisDTO.class)))
    public ResponseEntity<DashboardKpisDTO> kpis(
            @RequestParam @Parameter(description = "Período: diario, 7dias, 30dias, semestre") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/faturamento")
    @Operation(summary = "Evolução do faturamento ao longo do tempo")
    @ApiResponse(responseCode = "200", description = "Série temporal de faturamento", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TimeSeriesDataPointDTO.class))))
    public ResponseEntity<List<TimeSeriesDataPointDTO>> faturamento(
            @RequestParam @Parameter(description = "Data início (yyyy-MM-dd)") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)") String dataFim,
            @RequestParam @Parameter(description = "Intervalo: diario, semanal, mensal") String intervalo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/vendas")
    @Operation(summary = "Volume de vendas ao longo do tempo")
    @ApiResponse(responseCode = "200", description = "Série temporal de vendas", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TimeSeriesDataPointDTO.class))))
    public ResponseEntity<List<TimeSeriesDataPointDTO>> vendas(
            @RequestParam @Parameter(description = "Data início (yyyy-MM-dd)") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)") String dataFim,
            @RequestParam @Parameter(description = "Intervalo: diario, semanal, mensal") String intervalo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/top-produtos")
    @Operation(summary = "Ranking dos produtos mais vendidos")
    @ApiResponse(responseCode = "200", description = "Top produtos", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TopProdutoDTO.class))))
    public ResponseEntity<List<TopProdutoDTO>> topProdutos(
            @RequestParam(defaultValue = "5") @Parameter(description = "Quantidade no ranking") Integer limite,
            @RequestParam @Parameter(description = "Período: diario, 7dias, 30dias, semestre") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/receita-marca")
    @Operation(summary = "Faturamento agrupado por marca")
    @ApiResponse(responseCode = "200", description = "Receita por marca", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReceitaMarcaDTO.class))))
    public ResponseEntity<List<ReceitaMarcaDTO>> receitaMarca(
            @RequestParam @Parameter(description = "Período: diario, 7dias, 30dias, semestre") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/distribuicao-categoria")
    @Operation(summary = "Distribuição percentual de vendas por categoria")
    @ApiResponse(responseCode = "200", description = "Distribuição por categoria", content = @Content(array = @ArraySchema(schema = @Schema(implementation = DistribuicaoCategoriaDTO.class))))
    public ResponseEntity<List<DistribuicaoCategoriaDTO>> distribuicaoCategoria(
            @RequestParam @Parameter(description = "Período: diario, 7dias, 30dias, semestre") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/evolucao-clientes")
    @Operation(summary = "Crescimento da base de clientes ao longo do tempo")
    @ApiResponse(responseCode = "200", description = "Série temporal de clientes", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TimeSeriesDataPointDTO.class))))
    public ResponseEntity<List<TimeSeriesDataPointDTO>> evolucaoClientes(
            @RequestParam @Parameter(description = "Data início (yyyy-MM-dd)") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)") String dataFim,
            @RequestParam @Parameter(description = "Intervalo: diario, semanal, mensal") String intervalo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/volume-produtos")
    @Operation(summary = "Distribuição de vendas por volume de produto")
    @ApiResponse(responseCode = "200", description = "Distribuição por volume", content = @Content(array = @ArraySchema(schema = @Schema(implementation = DistribuicaoCategoriaDTO.class))))
    public ResponseEntity<List<DistribuicaoCategoriaDTO>> volumeProdutos(
            @RequestParam @Parameter(description = "Data início (yyyy-MM-dd)") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)") String dataFim) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/estoque-critico")
    @Operation(summary = "Produtos com estoque abaixo do mínimo")
    @ApiResponse(responseCode = "200", description = "Produtos em estoque crítico", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class))))
    public ResponseEntity<List<ProdutoResponseDTO>> estoqueCritico() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/produtos-parados")
    @Operation(summary = "Produtos sem vendas no período")
    @ApiResponse(responseCode = "200", description = "Produtos parados", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoParadoDTO.class))))
    public ResponseEntity<List<ProdutoParadoDTO>> produtosParados(
            @RequestParam(defaultValue = "30") @Parameter(description = "Dias sem venda") Integer diasSemVenda) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/clientes-ativos")
    @Operation(summary = "Quantidade de clientes ativos no período")
    @ApiResponse(responseCode = "200", description = "Clientes ativos", content = @Content(schema = @Schema(implementation = ClientesAtivosDTO.class)))
    public ResponseEntity<ClientesAtivosDTO> clientesAtivos(
            @RequestParam @Parameter(description = "Período: diario, 7dias, 30dias, semestre") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/margem-lucro")
    @Operation(summary = "Margem de lucro no período")
    @ApiResponse(responseCode = "200", description = "Margem de lucro", content = @Content(schema = @Schema(implementation = MargemLucroDTO.class)))
    public ResponseEntity<MargemLucroDTO> margemLucro(
            @RequestParam @Parameter(description = "Período: diario, 7dias, 30dias, semestre") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/giro-estoque")
    @Operation(summary = "Giro de estoque por produto")
    @ApiResponse(responseCode = "200", description = "Giro de estoque", content = @Content(array = @ArraySchema(schema = @Schema(implementation = GiroEstoqueDTO.class))))
    public ResponseEntity<List<GiroEstoqueDTO>> giroEstoque() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/funil-vendas")
    @Operation(summary = "Métricas do funil de vendas")
    @ApiResponse(responseCode = "200", description = "Funil de vendas", content = @Content(schema = @Schema(implementation = FunilVendasDTO.class)))
    public ResponseEntity<FunilVendasDTO> funilVendas(
            @RequestParam @Parameter(description = "Período: diario, 7dias, 30dias, semestre") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
