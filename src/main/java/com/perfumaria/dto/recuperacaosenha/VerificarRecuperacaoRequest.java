package com.perfumaria.dto.recuperacaosenha;

import java.util.List;
public record VerificarRecuperacaoRequest(List<RespostaRecuperacaoInput> respostas) {
    @Override public String toString() { return "VerificarRecuperacaoRequest[REDACTED]"; }
}