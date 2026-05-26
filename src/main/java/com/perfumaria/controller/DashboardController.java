package com.perfumaria.controller;

import com.perfumaria.dto.dashboard.*;
import com.perfumaria.dto.error.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
@Tag(name = "Dashboard")
public class DashboardController {

    @GetMapping("/kpis-dashboard")
    @Operation(summary = "KPIs do dashboard", description = "Retorna os KPIs do dashboard (vendas, faturamento, margem de lucro e clientes cadastrados) no periodo selecionado, com comparacao percentual em relacao ao periodo imediatamente anterior (dia -> 1 dia anterior; semana -> 7 dias anteriores; mes -> 30 dias anteriores).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "KPIs calculados com sucesso", content = @Content(schema = @Schema(implementation = DashboardKpisDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<DashboardKpisDTO> kpisDashboard(
            @RequestParam @Parameter(description = "Periodo: dia, semana, mes", example = "mes") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/top-produtos")
    @Operation(summary = "Ranking dos produtos mais vendidos", description = "Retorna o ranking dos produtos mais vendidos no periodo, ordenados pela quantidade vendida.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Top produtos retornados com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TopProdutoDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<TopProdutoDTO>> topProdutos(
            @RequestParam(defaultValue = "5") @Parameter(description = "Quantidade no ranking", example = "5") Integer limite,
            @RequestParam @Parameter(description = "Periodo: dia, semana, mes", example = "mes") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/distribuicao-categoria")
    @Operation(summary = "Faturamento por categoria", description = "Retorna o faturamento total agrupado por categoria de produto (sem filtro de periodo).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Faturamento por categoria", content = @Content(array = @ArraySchema(schema = @Schema(implementation = DistribuicaoCategoriaDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<DistribuicaoCategoriaDTO>> distribuicaoCategoria() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/evolucao-clientes")
    @Operation(summary = "Crescimento da base de clientes ao longo do tempo", description = "Retorna uma serie temporal mostrando a evolucao da quantidade de clientes cadastrados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Serie temporal de clientes", content = @Content(array = @ArraySchema(schema = @Schema(implementation = TimeSeriesDataPointDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<TimeSeriesDataPointDTO>> evolucaoClientes(
            @RequestParam @Parameter(description = "Data inicio (yyyy-MM-dd)", example = "2026-01-01") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)", example = "2026-03-31") String dataFim,
            @RequestParam @Parameter(description = "Intervalo: diario, semanal, mensal", example = "mensal") String intervalo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/volume-produtos")
    @Operation(summary = "Distribuição de vendas por volume de produto", description = "Retorna a distribuicao das vendas agrupadas pelo volume dos produtos vendidos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Distribuicao por volume", content = @Content(array = @ArraySchema(schema = @Schema(implementation = DistribuicaoCategoriaDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<DistribuicaoCategoriaDTO>> volumeProdutos(
            @RequestParam @Parameter(description = "Data inicio (yyyy-MM-dd)", example = "2026-01-01") String dataInicio,
            @RequestParam @Parameter(description = "Data fim (yyyy-MM-dd)", example = "2026-03-31") String dataFim) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/estoque-critico")
    @Operation(summary = "Produtos em estoque crítico", description = "Retorna a lista de produtos em situacao de estoque critico, contendo apenas o nome do produto e as unidades vendidas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produtos em estoque critico", content = @Content(array = @ArraySchema(schema = @Schema(implementation = EstoqueCriticoDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<EstoqueCriticoDTO>> estoqueCritico() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/produtos-parados")
    @Operation(summary = "Produtos sem vendas no período", description = "Retorna produtos que nao tiveram nenhuma venda no numero de dias informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produtos parados", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoParadoDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<ProdutoParadoDTO>> produtosParados(
            @RequestParam(defaultValue = "30") @Parameter(description = "Dias sem venda", example = "30") Integer diasSemVenda) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/clientes-ativos")
    @Operation(summary = "Quantidade de clientes ativos no período", description = "Retorna a quantidade de clientes que realizaram pelo menos uma compra no periodo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Clientes ativos", content = @Content(schema = @Schema(implementation = ClientesAtivosDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<ClientesAtivosDTO> clientesAtivos(
            @RequestParam @Parameter(description = "Periodo: diario, 7dias, 30dias, semestre", example = "30dias") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/margem-lucro")
    @Operation(summary = "Margem de lucro no período", description = "Calcula a margem de lucro (receita - custo) e o percentual de margem no periodo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Margem de lucro", content = @Content(schema = @Schema(implementation = MargemLucroDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<MargemLucroDTO> margemLucro(
            @RequestParam @Parameter(description = "Periodo: diario, 7dias, 30dias, semestre", example = "30dias") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/giro-estoque")
    @Operation(summary = "Giro de estoque por produto", description = "Retorna o indice de giro de estoque de cada produto, indicando a velocidade de renovacao do estoque.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Giro de estoque", content = @Content(array = @ArraySchema(schema = @Schema(implementation = GiroEstoqueDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<GiroEstoqueDTO>> giroEstoque() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/funil-vendas")
    @Operation(summary = "Métricas do funil de vendas", description = "Retorna metricas do funil de vendas: total de pedidos, pedidos ganhos e taxa de conversao no periodo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Funil de vendas", content = @Content(schema = @Schema(implementation = FunilVendasDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<FunilVendasDTO> funilVendas(
            @RequestParam @Parameter(description = "Periodo: diario, 7dias, 30dias, semestre", example = "30dias") String periodo) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
