package com.perfumaria.repository;

public interface VendaResumoProjection {
    Long getFinalizadas();

    Long getCanceladas();

    Long getPendentes();

    Double getFaturamento();
}
