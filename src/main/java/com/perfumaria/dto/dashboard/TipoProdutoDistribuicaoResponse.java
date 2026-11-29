package com.perfumaria.dto.dashboard;

import java.math.BigDecimal;

public record TipoProdutoDistribuicaoResponse(
        String tipo,
        String rotulo,
        BigDecimal valor) {
}
