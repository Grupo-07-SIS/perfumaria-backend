package com.perfumaria.dto.dashboard;

import java.util.List;

public record EstoqueCriticoResponse(List<ProdutoCriticoResponse> produtos) {
}