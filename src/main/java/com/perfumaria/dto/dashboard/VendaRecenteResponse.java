package com.perfumaria.dto.dashboard;

import com.perfumaria.model.StatusVenda;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VendaRecenteResponse(
        Long vendaId,
        String cliente,
        BigDecimal valor,
        LocalDateTime dataVenda,
        String formaPagamento,
        StatusVenda status) {
}