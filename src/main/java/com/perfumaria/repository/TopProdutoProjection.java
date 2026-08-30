package com.perfumaria.repository;

public interface TopProdutoProjection {
    Long getProdutoId();
    String getNomeProduto();
    String getCategoria();
    Long getQuantidadeVendas();
}