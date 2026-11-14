package com.perfumaria.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class RespostaSegurancaHasherTest {
    private final RespostaSegurancaHasher hasher = new RespostaSegurancaHasher();

    @ParameterizedTest
    @ValueSource(strings = {"Joao, Silva.", "joão, Silva.", "João, Silva", " João, Silva.", "João, Silva. ", "João,  Silva.", "Joa\u0303o, Silva."})
    void givenRespostaExataWhenAlteradaThenNaoCoincide(String alterada) {
        String hash = hasher.hash("João, Silva.");
        assertTrue(hasher.matches("João, Silva.", hash));
        assertFalse(hasher.matches(alterada, hash));
    }

    @Test
    void comparaAlemDos72BytesComSaltEFormatoVersionado() {
        String resposta = "á".repeat(100) + " fim ";
        String hash = hasher.hash(resposta);
        assertTrue(hash.startsWith("{pbkdf2-sha256-v1}"));
        assertNotEquals(hash, hasher.hash(resposta));
        assertTrue(hasher.matches(resposta, hash));
        assertFalse(hasher.matches("á".repeat(100) + " Fim ", hash));
    }
}