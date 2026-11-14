package com.perfumaria.service;

import com.perfumaria.dto.seguranca.PerguntaSegurancaInput;
import com.perfumaria.dto.recuperacaosenha.RespostaRecuperacaoInput;
import com.perfumaria.exception.SegurancaException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class SegurancaValidacao {
    private SegurancaValidacao() { }
    public static List<PerguntaSegurancaInput> perguntas(List<PerguntaSegurancaInput> entradas) {
        if (entradas == null || entradas.size() != 3) throw SegurancaException.dados();
        Set<Integer> ordens = new HashSet<>();
        Set<String> textos = new HashSet<>();
        List<PerguntaSegurancaInput> validadas = new ArrayList<>();
        for (var p : entradas) {
            if (p == null || p.pergunta() == null || !ordem(p.ordem()) || !ordens.add(p.ordem())) throw SegurancaException.dados();
            String texto = p.pergunta().trim();
            if (texto.isBlank() || texto.codePointCount(0, texto.length()) > 255 || !StandardCharsets.UTF_8.newEncoder().canEncode(texto) || !textos.add(texto)) throw SegurancaException.dados();
            resposta(p.resposta());
            validadas.add(new PerguntaSegurancaInput(p.ordem(), texto, p.resposta()));
        }
        return validadas.stream().sorted(Comparator.comparing(PerguntaSegurancaInput::ordem)).toList();
    }
    private static boolean ordem(Integer ordem) { return ordem != null && ordem >= 1 && ordem <= 3; }
    public static Map<Integer, String> respostas(List<RespostaRecuperacaoInput> entradas) {
        if (entradas == null || entradas.size() != 3) throw SegurancaException.dados();
        Map<Integer, String> respostas = new HashMap<>();
        for (var r : entradas) {
            if (r == null || !ordem(r.ordem()) || respostas.containsKey(r.ordem())) throw SegurancaException.dados();
            resposta(r.resposta()); respostas.put(r.ordem(), r.resposta());
        }
        return respostas;
    }
    public static void resposta(String resposta) { tamanho(resposta, 1, 1024); }
    public static void senha(String senha, String confirmacao) {
        tamanho(senha, 8, 72);
        if (!senha.equals(confirmacao)) throw SegurancaException.dados();
    }
    private static void tamanho(String texto, int min, int max) {
        if (texto == null || texto.isBlank() || !StandardCharsets.UTF_8.newEncoder().canEncode(texto)) throw SegurancaException.dados();
        int bytes = texto.getBytes(StandardCharsets.UTF_8).length;
        if (bytes < min || bytes > max) throw SegurancaException.dados();
    }
}