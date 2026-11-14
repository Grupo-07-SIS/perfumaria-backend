package com.perfumaria.repository;

public interface SerieTemporalProjection {
    Integer getAno();
    Integer getMes();
    Integer getDia();
    Integer getHora();
    Long getVendas();
    Double getFaturamento();
}
