package com.perfumaria.mapper;

import com.perfumaria.dto.seguranca.*;
import com.perfumaria.model.PerguntaSegurancaUsuario;
import java.util.List;

public final class PerguntasSegurancaMapper {
    private PerguntasSegurancaMapper() { }
    public static List<PerguntaSegurancaResponse> publicas(List<PerguntaSegurancaUsuario> perguntas) {
        return perguntas.stream().map(p -> new PerguntaSegurancaResponse(p.getOrdem(), p.getPergunta())).toList();
    }
    public static boolean completo(List<PerguntaSegurancaUsuario> perguntas) {
        return perguntas.size() == 3 && perguntas.stream().map(PerguntaSegurancaUsuario::getOrdem).sorted().toList().equals(List.of(1, 2, 3));
    }
}