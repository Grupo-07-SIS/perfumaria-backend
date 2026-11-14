package com.perfumaria.service;

import com.perfumaria.dto.recuperacaosenha.*;
import com.perfumaria.exception.SegurancaException;
import com.perfumaria.mapper.PerguntasSegurancaMapper;
import com.perfumaria.model.*;
import com.perfumaria.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
// Somente erros esperados fazem commit dos contadores; erros SQL/encoder continuam fazendo rollback.
@Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED,
    noRollbackFor = SegurancaException.class)
public class RecuperacaoSenhaService {
    private final UsuarioRepository usuarios;
    private final PerguntaSegurancaRepository perguntas;
    private final RecuperacaoSenhaRepository recuperacoes;
    private final RespostaSegurancaHasher respostas;
    private final TokenRecuperacaoService tokens;
    private final RateLimitService limites;
    private final PasswordEncoder senhas;
    private final Clock clock;
    @Value("${recuperacao.desafio-ttl:PT10M}") private Duration desafioTtl;
    @Value("${recuperacao.redefinicao-ttl:PT5M}") private Duration redefinicaoTtl;
    public RecuperacaoSenhaService(UsuarioRepository usuarios, PerguntaSegurancaRepository perguntas,
            RecuperacaoSenhaRepository recuperacoes, RespostaSegurancaHasher respostas, TokenRecuperacaoService tokens,
            RateLimitService limites, PasswordEncoder senhas, Clock clock) {
        this.usuarios = usuarios; this.perguntas = perguntas; this.recuperacoes = recuperacoes;
        this.respostas = respostas; this.tokens = tokens; this.limites = limites; this.senhas = senhas; this.clock = clock;
    }
    public DesafioRecuperacaoResponse iniciar(String email, String ip) {
        if (email == null || email.isBlank() || email.length() > 254) throw SegurancaException.dados();
        Optional<UUID> encontrado = usuarios.idByEmail(email);
        Usuario usuario = encontrado.isEmpty() ? null : usuarios.lockById(encontrado.get()).orElse(null);
        var anteriores = usuario == null ? List.<RecuperacaoSenha>of() : recuperacoes.findByUsuarioIdUsuario(usuario.getIdUsuario());
        limites.iniciar(email, ip);
        if (usuario == null || !Integer.valueOf(1).equals(usuario.getStatus())) throw indisponivel();
        var conjunto = perguntas.findByUsuarioIdUsuarioOrderByOrdem(usuario.getIdUsuario());
        if (!PerguntasSegurancaMapper.completo(conjunto)) throw indisponivel();
        limites.verificarConta(usuario.getIdUsuario());
        // Evita acúmulo de capabilities; início não zera falhas globais.
        anteriores.forEach(RecuperacaoSenha::revogar);
        String token = tokens.gerar(); Instant expira = clock.instant().plus(desafioTtl);
        recuperacoes.save(new RecuperacaoSenha(usuario, tokens.hash(token), clock.instant(), expira));
        return new DesafioRecuperacaoResponse(token, expira, PerguntasSegurancaMapper.publicas(conjunto));
    }
    private SegurancaException indisponivel() {
        return new SegurancaException(401, "RECUPERACAO_INDISPONIVEL. Procure um administrador.");
    }
    private String hashComLimite(String token, String ip) {
        try { return tokens.hash(token); }
        catch (SegurancaException e) { limites.verificarIp(ip); throw e; }
    }
    private Usuario lockUsuario(Optional<UUID> id, String ip) {
        if (id.isEmpty()) { limites.verificarIp(ip); throw SegurancaException.invalido(); }
        return usuarios.lockById(id.get()).orElseThrow(SegurancaException::invalido);
    }
    private void validar(Usuario usuario, RecuperacaoSenha recuperacao, RecuperacaoSenha.Fase fase) {
        if (!Integer.valueOf(1).equals(usuario.getStatus()) || recuperacao.getFase() != fase
                || !clock.instant().isBefore(recuperacao.getExpiraEm())) throw SegurancaException.invalido();
    }
    public AutorizacaoRecuperacaoResponse verificar(String token, VerificarRecuperacaoRequest request, String ip) {
        String hash = hashComLimite(token, ip);
        Usuario usuario = lockUsuario(recuperacoes.usuarioDesafio(hash), ip);
        RecuperacaoSenha recuperacao = recuperacoes.findByTokenDesafioHash(hash).orElseThrow(SegurancaException::invalido);
        limites.verificarIp(ip);
        validar(usuario, recuperacao, RecuperacaoSenha.Fase.PERGUNTAS);
        limites.verificarConta(usuario.getIdUsuario());
        if (request == null) throw SegurancaException.dados();
        var entradas = SegurancaValidacao.respostas(request.respostas());
        var conjunto = perguntas.findByUsuarioIdUsuarioOrderByOrdem(usuario.getIdUsuario());
        if (!PerguntasSegurancaMapper.completo(conjunto)) throw SegurancaException.invalido();
        boolean correto = true;
        for (var p : conjunto) correto &= respostas.matches(entradas.get(p.getOrdem()), p.getRespostaHash());
        if (!correto) {
            recuperacao.falhou(); limites.falhaConta(usuario.getIdUsuario());
            throw SegurancaException.invalido();
        }
        String redefinicao = tokens.gerar(); Instant expira = clock.instant().plus(redefinicaoTtl);
        recuperacao.autorizar(tokens.hash(redefinicao), expira);
        return new AutorizacaoRecuperacaoResponse(redefinicao, expira);
    }
    public void redefinir(String token, RedefinirSenhaRequest request, String ip) {
        String hash = hashComLimite(token, ip);
        Usuario usuario = lockUsuario(recuperacoes.usuarioRedefinicao(hash), ip);
        RecuperacaoSenha recuperacao = recuperacoes.findByTokenRedefinicaoHash(hash).orElseThrow(SegurancaException::invalido);
        var anteriores = recuperacoes.findByUsuarioIdUsuario(usuario.getIdUsuario());
        limites.verificarIp(ip);
        validar(usuario, recuperacao, RecuperacaoSenha.Fase.REDEFINICAO);
        limites.verificarConta(usuario.getIdUsuario());
        if (request == null) throw SegurancaException.dados();
        SegurancaValidacao.senha(request.novaSenha(), request.confirmacao());
        String senhaHash = senhas.encode(request.novaSenha());
        int novaVersao = Math.incrementExact(usuario.getVersaoAutenticacao());
        usuario.setSenha(senhaHash); usuario.setVersaoAutenticacao(novaVersao);
        recuperacao.consumir(clock.instant());
        anteriores.forEach(RecuperacaoSenha::revogar);
    }
}