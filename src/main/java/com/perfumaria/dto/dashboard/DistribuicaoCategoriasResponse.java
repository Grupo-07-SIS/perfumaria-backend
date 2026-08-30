package com.perfumaria.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record DistribuicaoCategoriasResponse(
        List<CategoriaDistribuicaoResponse> categorias,
        BigDecimal totalPeriodo) {
}