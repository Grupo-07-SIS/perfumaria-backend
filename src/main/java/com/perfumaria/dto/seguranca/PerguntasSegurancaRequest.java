package com.perfumaria.dto.seguranca;

import java.util.List;
public record PerguntasSegurancaRequest(String senhaAtual, List<PerguntaSegurancaInput> perguntas) {
    @Override public String toString() { return "PerguntasSegurancaRequest[REDACTED]"; }
}