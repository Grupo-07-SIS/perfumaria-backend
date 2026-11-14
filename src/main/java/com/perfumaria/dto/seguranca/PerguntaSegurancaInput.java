package com.perfumaria.dto.seguranca;

public record PerguntaSegurancaInput(Integer ordem, String pergunta, String resposta) {
    @Override public String toString() { return "PerguntaSegurancaInput[REDACTED]"; }
}