package com.perfumaria.repository;

public interface VendaTotaisProjection {
    Long getTotalVendas();

    Long getTotalVendasFinalizadas();

    Double getFaturamentoTotal();
}