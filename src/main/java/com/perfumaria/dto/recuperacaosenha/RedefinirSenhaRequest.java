package com.perfumaria.dto.recuperacaosenha;
public record RedefinirSenhaRequest(String novaSenha, String confirmacao) {
    @Override public String toString() { return "RedefinirSenhaRequest[REDACTED]"; }
}