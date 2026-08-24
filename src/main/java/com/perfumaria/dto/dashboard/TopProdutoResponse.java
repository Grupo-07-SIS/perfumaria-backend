package com.perfumaria.dto.dashboard;

public record TopProdutoResponse(
        Integer posicao,
        Long produtoId,
        String nomeProduto,
        String categoria,
        Long quantidadeVendas) {
}