package com.perfumaria.service;

import com.perfumaria.dto.seguranca.*;
import com.perfumaria.exception.SegurancaException;
import com.perfumaria.mapper.PerguntasSegurancaMapper;
import com.perfumaria.model.*;
import com.perfumaria.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.*;

@Service
public class PerguntasSegurancaService {
    private final UsuarioRepository usuarios;
    private final PerguntaSegurancaRepository perguntas;
    private final RecuperacaoSenhaRepository recuperacoes;
    private final PasswordEncoder senhas;
    private final RespostaSegurancaHasher respostas;
    private final Clock clock;
    public PerguntasSegurancaService(UsuarioRepository usuarios, PerguntaSegurancaRepository perguntas,
            RecuperacaoSenhaRepository recuperacoes, PasswordEncoder senhas, RespostaSegurancaHasher respostas, Clock clock) {
        this.usuarios = usuarios; this.perguntas = perguntas; this.recuperacoes = recuperacoes;
        this.senhas = senhas; this.respostas = respostas; this.clock = clock;
    }
    @Transactional(readOnly = true)
    public List<PerguntaSegurancaResponse> listar(UUID id) {
        return PerguntasSegurancaMapper.publicas(perguntas.findByUsuarioIdUsuarioOrderByOrdem(id));
    }
    @Transactional(readOnly = true)
    public PerguntasSegurancaStatus status(UUID id) {
        var conjunto = perguntas.findByUsuarioIdUsuarioOrderByOrdem(id);
        return new PerguntasSegurancaStatus(conjunto.size(), PerguntasSegurancaMapper.completo(conjunto));
    }
    @Transactional
    public void substituir(UUID id, PerguntasSegurancaRequest request) {
        if (request == null) throw SegurancaException.dados();
        var entradas = SegurancaValidacao.perguntas(request.perguntas());
        Usuario usuario = usuarios.lockById(id).orElseThrow(SegurancaException::invalido);
        if (!Integer.valueOf(1).equals(usuario.getStatus()) || request.senhaAtual() == null
                || request.senhaAtual().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
                || !senhas.matches(request.senhaAtual(), usuario.getSenha())) throw SegurancaException.invalido();
        // Gerar todos os hashes antes de excluir; qualquer falha inesperada causa rollback integral.
        var novos = entradas.stream().map(p -> new PerguntaSegurancaUsuario(usuario, p.ordem(), p.pergunta(), respostas.hash(p.resposta()), clock.instant())).toList();
        perguntas.deleteByUsuarioIdUsuario(id); perguntas.flush();
        perguntas.saveAll(novos);
        recuperacoes.findByUsuarioIdUsuario(id).forEach(RecuperacaoSenha::revogar);
    }
}