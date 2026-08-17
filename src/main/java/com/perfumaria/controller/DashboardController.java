package com.perfumaria.controller;

import com.perfumaria.dto.dashboard.DashboardKpisDTO;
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
}
