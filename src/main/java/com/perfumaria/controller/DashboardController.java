package com.perfumaria.controller;

import com.perfumaria.dto.dashboard.DashboardKpisDTO;
import com.perfumaria.dto.dashboard.EstoqueCriticoResponse;
import com.perfumaria.dto.dashboard.DistribuicaoCategoriasResponse;
import com.perfumaria.dto.dashboard.DistribuicaoTiposProdutoResponse;
import com.perfumaria.dto.dashboard.TopProdutosResponse;
import com.perfumaria.dto.dashboard.VendasRecentesResponse;
import com.perfumaria.dto.dashboard.VendasPorCanalResponse;
import com.perfumaria.dto.dashboard.SerieTemporalResponseDTO;
import com.perfumaria.dto.dashboard.AgrupamentoTemporal;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/dashboard")
@Tag(name = "Dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/kpis")
    @Operation(summary = "KPIs consolidados do dashboard", description = "Retorna métricas de vendas, produtos, clientes e estoque no período informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "KPIs calculados com sucesso", content = @Content(schema = @Schema(implementation = DashboardKpisDTO.class))),
            @ApiResponse(responseCode = "400", description = "Intervalo de datas inválido", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<DashboardKpisDTO> buscarKpis(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "Data inicial inclusiva (ISO yyyy-MM-dd)", example = "2026-01-01") LocalDate dataInicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "Data final inclusiva (ISO yyyy-MM-dd)", example = "2026-03-31") LocalDate dataFim) {
        return ResponseEntity.ok(dashboardService.buscarKpis(dataInicio, dataFim));
    }

    @GetMapping("/vendas-por-canal")
    @Operation(summary = "Vendas finalizadas por canal", description = "Conta vendas presenciais, WhatsApp e Site da organizacao autenticada no periodo inclusivo informado.")
    public ResponseEntity<VendasPorCanalResponse> buscarVendasPorCanal(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return ResponseEntity.ok(dashboardService.buscarVendasPorCanal(dataInicio, dataFim));
    }

    @GetMapping("/estoque-critico")
    @Operation(summary = "Produtos com estoque crítico", description = "Retorna os quatro produtos mais críticos, priorizando os esgotados.")
    public ResponseEntity<EstoqueCriticoResponse> buscarEstoqueCritico() {
        return ResponseEntity.ok(dashboardService.buscarEstoqueCritico());
    }

    @GetMapping("/vendas-recentes")
    @Operation(summary = "Vendas recentes", description = "Retorna as seis vendas mais recentes.")
    public ResponseEntity<VendasRecentesResponse> buscarVendasRecentes() {
        return ResponseEntity.ok(dashboardService.buscarVendasRecentes());
    }

    @GetMapping("/distribuicao-categorias")
    @Operation(summary = "Distribuição por categoria", description = "Retorna o faturamento por categoria no período.")
    public ResponseEntity<DistribuicaoCategoriasResponse> buscarDistribuicaoCategorias(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return ResponseEntity.ok(dashboardService.buscarDistribuicaoCategorias(dataInicio, dataFim));
    }

    @GetMapping("/distribuicao-tipos-produto")
    @Operation(summary = "Distribuição por tipo de produto",
            description = "Retorna o faturamento de vendas finalizadas agrupado em Perfumes, Body Splash e Decants no período.")
    public ResponseEntity<DistribuicaoTiposProdutoResponse> buscarDistribuicaoTiposProduto(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return ResponseEntity.ok(dashboardService.buscarDistribuicaoTiposProduto(dataInicio, dataFim));
    }

    @GetMapping("/top-produtos")
    @Operation(summary = "Top cinco produtos", description = "Retorna os cinco produtos mais vendidos no período.")
    public ResponseEntity<TopProdutosResponse> buscarTopProdutos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return ResponseEntity.ok(dashboardService.buscarTopProdutos(dataInicio, dataFim));
    }

    @GetMapping("/series-temporais")
    @Operation(summary = "Séries temporais do dashboard",
            description = "Agrega vendas por hora, dia ou mês no fuso local America/Sao_Paulo. Intervalo inclusivo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Série agregada com buckets vazios preenchidos"),
            @ApiResponse(responseCode = "400", description = "Datas ausentes/invertidas ou agrupamento inválido"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso restrito a administradores")
    })
    public ResponseEntity<SerieTemporalResponseDTO> buscarSerieTemporal(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam AgrupamentoTemporal agrupamento) {
        return ResponseEntity.ok(dashboardService.buscarSerieTemporal(dataInicio, dataFim, agrupamento));
    }
}
