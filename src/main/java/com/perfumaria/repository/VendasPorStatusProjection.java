package com.perfumaria.repository;

import com.perfumaria.model.StatusVenda;

public interface VendasPorStatusProjection {
    StatusVenda getStatus();

    Long getTotal();
}