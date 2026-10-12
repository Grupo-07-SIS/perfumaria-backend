package com.perfumaria.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GerenciadorTokenJwtTest {

    private static final String JWT_SECRET = Base64.getEncoder().encodeToString(
            "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    @Test
    void exigeSegredoFornecidoExplicitamenteForaDeDevETest() {
        GerenciadorTokenJwt gerenciador = novoGerenciador("prod", JWT_SECRET, false, false);

        assertThrows(IllegalStateException.class, gerenciador::validarSegredoConfigurado);
    }

    @Test
    void aceitaSegredoForteFornecidoPorVariavelEmProducao() {
        GerenciadorTokenJwt gerenciador = novoGerenciador("prod", JWT_SECRET, true, false);

        assertDoesNotThrow(gerenciador::validarSegredoConfigurado);
    }

    @Test
    void rejeitaConsoleH2HabilitadoForaDosPerfisLocais() {
        GerenciadorTokenJwt gerenciador = novoGerenciador("prod", JWT_SECRET, true, true);

        assertThrows(IllegalStateException.class, gerenciador::validarSegredoConfigurado);
    }

    private GerenciadorTokenJwt novoGerenciador(
            String perfil, String secret, boolean variavelConfigurada, boolean consoleH2) {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles(perfil);
        environment.setProperty("spring.h2.console.enabled", Boolean.toString(consoleH2));
        if (variavelConfigurada) {
            environment.setProperty("JWT_SECRET", secret);
        }
        GerenciadorTokenJwt gerenciador = new GerenciadorTokenJwt();
        ReflectionTestUtils.setField(gerenciador, "secret", secret);
        ReflectionTestUtils.setField(gerenciador, "environment", environment);
        return gerenciador;
    }
}
