package com.perfumaria.dto.recuperacaosenha;

import jakarta.validation.constraints.*;
public record IniciarRecuperacaoRequest(@NotBlank @Email @Size(max = 254) String email) {
    @Override public String toString() { return "IniciarRecuperacaoRequest[REDACTED]"; }
}