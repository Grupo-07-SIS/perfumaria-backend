package com.perfumaria.dto.dashboard;

import com.perfumaria.model.StatusVenda;

import java.math.BigDecimal;
public record VendaRecenteResponse(
        Long vendaId,
        String cliente,
        BigDecimal valor,
        String dataHoraVenda,
        String formaPagamento,
        StatusVenda status) {
}