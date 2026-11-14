package com.perfumaria.dto.recuperacaosenha;

import java.time.Instant;
public record AutorizacaoRecuperacaoResponse(String tokenRedefinicao, Instant expiraEm) {
    @Override public String toString() { return "AutorizacaoRecuperacaoResponse[REDACTED]"; }
}