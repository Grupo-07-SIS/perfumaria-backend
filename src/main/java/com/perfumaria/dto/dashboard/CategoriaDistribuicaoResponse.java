package com.perfumaria.dto.dashboard;

import java.math.BigDecimal;

public record CategoriaDistribuicaoResponse(
        Long categoriaId,
        String categoria,
        BigDecimal valor) {
}