package com.perfumaria.dto.dashboard;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SerieTemporalPontoDTO(LocalDateTime inicio, String rotulo, long vendas, BigDecimal faturamento) { }
