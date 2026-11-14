package com.perfumaria.dto.recuperacaosenha;

import com.perfumaria.dto.seguranca.PerguntaSegurancaResponse;
import java.time.Instant;
import java.util.List;
public record DesafioRecuperacaoResponse(String tokenDesafio, Instant expiraEm, List<PerguntaSegurancaResponse> perguntas) {
    @Override public String toString() { return "DesafioRecuperacaoResponse[REDACTED]"; }
}