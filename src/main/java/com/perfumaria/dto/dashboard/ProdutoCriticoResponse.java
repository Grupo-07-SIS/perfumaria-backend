package com.perfumaria.dto.dashboard;

public record ProdutoCriticoResponse(
        Long produtoId,
        String nome,
        Integer quantidadeDisponivel) {
}