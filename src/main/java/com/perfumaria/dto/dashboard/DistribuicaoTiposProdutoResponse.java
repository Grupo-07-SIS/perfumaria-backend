package com.perfumaria.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record DistribuicaoTiposProdutoResponse(
        List<TipoProdutoDistribuicaoResponse> tipos,
        BigDecimal totalPeriodo) {
}
