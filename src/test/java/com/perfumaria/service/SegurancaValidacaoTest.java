package com.perfumaria.service;

import com.perfumaria.dto.seguranca.PerguntaSegurancaInput;
import com.perfumaria.exception.SegurancaException;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SegurancaValidacaoTest {
    @Test
    void perguntasTrimRespostasExatas() {
        var pares = SegurancaValidacao.perguntas(List.of(
            new PerguntaSegurancaInput(1, "  Primeiro?  ", " Á. "),
            new PerguntaSegurancaInput(2, " Segundo? ", "á".repeat(100)),
            new PerguntaSegurancaInput(3, "Terceiro?", "Resposta")));
        assertEquals("Primeiro?", pares.get(0).pergunta());
        assertEquals(" Á. ", pares.get(0).resposta());
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.perguntas(List.of(
            pares.get(0), new PerguntaSegurancaInput(2, " Primeiro? ", "r"), pares.get(2))));
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.perguntas(pares.subList(0, 2)));
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.perguntas(List.of(pares.get(0), pares.get(0), pares.get(2))));
    }

    @Test
    void limitesUtf8SemNormalizar() {
        SegurancaValidacao.resposta("á".repeat(512));
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.resposta("á".repeat(513)));
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.resposta(" \t\n"));
        SegurancaValidacao.senha("á".repeat(36), "á".repeat(36));
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.senha("á".repeat(37), "á".repeat(37)));
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.senha("1234567", "1234567"));
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.senha(" senha123 ", "senha123"));
    }
}