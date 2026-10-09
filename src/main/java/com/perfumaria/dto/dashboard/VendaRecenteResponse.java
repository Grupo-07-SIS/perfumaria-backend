package com.perfumaria.dto.dashboard;

import com.perfumaria.model.StatusVenda;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VendaRecenteResponse(
        Long vendaId,
        String cliente,
        BigDecimal valor,
        LocalDate dataVenda,
        String formaPagamento,
        StatusVenda status) {
}