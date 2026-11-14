package com.perfumaria.service;

import com.perfumaria.dto.seguranca.PerguntaSegurancaInput;
import com.perfumaria.dto.recuperacaosenha.RespostaRecuperacaoInput;
import com.perfumaria.exception.SegurancaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class SegurancaValidacaoExemplosTest {
    private List<PerguntaSegurancaInput> pares() {
        return List.of(new PerguntaSegurancaInput(1, "um", "a"), new PerguntaSegurancaInput(2, "dois", "b"), new PerguntaSegurancaInput(3, "três", "c"));
    }
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n", "\u2003", "\uD800"})
    void respostasInvalidasSemTruncamento(String resposta) {
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.resposta(resposta));
    }
    @Test
    void quatroParesOrdensInvalidasPerguntasBrancasOuAcimaLimite() {
        List<PerguntaSegurancaInput> quatro = new ArrayList<>(pares()); quatro.add(pares().get(0));
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.perguntas(quatro));
        for (Integer ordem : Arrays.asList(null, 0, 4)) {
            assertThrows(SegurancaException.class, () -> SegurancaValidacao.perguntas(List.of(new PerguntaSegurancaInput(ordem, "um", "a"), pares().get(1), pares().get(2))));
        }
        for (String pergunta : Arrays.asList(null, "  ", "p".repeat(256))) {
            assertThrows(SegurancaException.class, () -> SegurancaValidacao.perguntas(List.of(new PerguntaSegurancaInput(1, pergunta, "a"), pares().get(1), pares().get(2))));
        }
        String max = "p".repeat(255);
        assertEquals(max, SegurancaValidacao.perguntas(List.of(new PerguntaSegurancaInput(1, "  " + max + "  ", "a"), pares().get(1), pares().get(2))).get(0).pergunta());
        assertThrows(SegurancaException.class, () -> SegurancaValidacao.respostas(List.of(new RespostaRecuperacaoInput(1, "a"), new RespostaRecuperacaoInput(1, "b"), new RespostaRecuperacaoInput(3, "c"))));
    }
}