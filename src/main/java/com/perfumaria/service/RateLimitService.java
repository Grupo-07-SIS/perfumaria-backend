package com.perfumaria.service;

import com.perfumaria.config.GerenciadorTokenJwt;
import com.perfumaria.exception.SegurancaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

/** Mutex no banco elimina corrida de criação/atualização de chaves entre instâncias.
 * Sempre adquirido depois de Usuario/RecuperacaoSenha, nunca na ordem inversa. */
@Service
@Transactional(propagation = Propagation.MANDATORY, noRollbackFor = SegurancaException.class)
public class RateLimitService {
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final byte[] key;
    @Value("${recuperacao.iniciar-email-max:5}") private int iniciarEmailMax;
    @Value("${recuperacao.iniciar-ip-max:20}") private int iniciarIpMax;
    @Value("${recuperacao.verificar-ip-max:20}") private int verificarIpMax;
    @Value("${recuperacao.iniciar-janela:PT15M}") private Duration iniciarJanela;
    @Value("${recuperacao.ip-janela:PT15M}") private Duration ipJanela;
    private static final Duration CONTA_JANELA = Duration.ofHours(8);
    private static final int CONTA_MAX = 5;
    private static final String MUTEX = "0".repeat(64);

    public RateLimitService(JdbcTemplate jdbc, Clock clock, GerenciadorTokenJwt jwt,
            @Value("${recuperacao.hmac-secret:}") String secret) {
        this.jdbc = jdbc; this.clock = clock;
        // Segredo dedicado Base64 ou derivação HMAC com separação de domínio da chave JWT existente.
        this.key = secret.isBlank() ? jwt.derivarChaveRecuperacao() : Base64.getDecoder().decode(secret);
        if (key.length < 32) throw new IllegalArgumentException("RECUPERACAO_HMAC_SECRET deve conter pelo menos 32 bytes");
    }

    private void lock() {
        jdbc.queryForObject("SELECT contador FROM LimiteRecuperacaoSenha WHERE chaveHash=? AND escopo='MUTEX' FOR UPDATE", Integer.class, MUTEX);
    }
    private String chave(String escopo, String identidade) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal((escopo + "\u0000" + identidade).getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException e) { throw new IllegalStateException("HMAC indisponível", e); }
    }
    private record Estado(int contador, Instant expira) { }
    private static LocalDateTime utc(Instant instante) { return LocalDateTime.ofInstant(instante, ZoneOffset.UTC); }
    private Estado estado(String escopo, String hash) {
        var rows = jdbc.query("SELECT contador, expiraEm FROM LimiteRecuperacaoSenha WHERE chaveHash=? AND escopo=? FOR UPDATE",
            (rs, n) -> new Estado(rs.getInt(1), rs.getObject(2, LocalDateTime.class).toInstant(ZoneOffset.UTC)), hash, escopo);
        if (rows.isEmpty()) return null;
        Estado estado = rows.get(0);
        if (!clock.instant().isBefore(estado.expira())) {
            // Expiração fixa: zera, sem iniciar outra janela até a próxima ocorrência real.
            jdbc.update("UPDATE LimiteRecuperacaoSenha SET contador=0,bloqueadoAte=NULL WHERE chaveHash=? AND escopo=?", hash, escopo);
            return new Estado(0, estado.expira());
        }
        return estado;
    }
    private void permitido(Estado estado, int max) {
        if (max < 1) throw new IllegalStateException("Limite deve ser positivo");
        if (estado != null && estado.contador() >= max && clock.instant().isBefore(estado.expira())) {
            long segundos = Math.max(1, (Duration.between(clock.instant(), estado.expira()).toMillis() + 999) / 1000);
            throw new SegurancaException(429, "Limite de recuperação atingido. Tente novamente mais tarde.", segundos);
        }
    }
    private void consumir(String escopo, String identidade, int max, Duration janela) {
        if (janela.isNegative() || janela.isZero()) throw new IllegalStateException("Janela deve ser positiva");
        String hash = chave(escopo, identidade);
        Estado estado = estado(escopo, hash); permitido(estado, max);
        Instant agora = clock.instant();
        Instant expira = estado == null || !agora.isBefore(estado.expira()) ? agora.plus(janela) : estado.expira();
        int contador = estado == null ? 1 : estado.contador() + 1;
        LocalDateTime bloqueio = contador >= max ? utc(expira) : null;
        if (estado == null) {
            jdbc.update("INSERT INTO LimiteRecuperacaoSenha(chaveHash,escopo,inicioJanela,expiraEm,contador,bloqueadoAte) VALUES(?,?,?,?,?,?)",
                hash, escopo, utc(agora), utc(expira), contador, bloqueio);
        } else {
            if (!agora.isBefore(estado.expira())) {
                jdbc.update("UPDATE LimiteRecuperacaoSenha SET inicioJanela=? WHERE chaveHash=? AND escopo=?", utc(agora), hash, escopo);
            }
            jdbc.update("UPDATE LimiteRecuperacaoSenha SET expiraEm=?,contador=?,bloqueadoAte=? WHERE chaveHash=? AND escopo=?",
                utc(expira), contador, bloqueio, hash, escopo);
        }
    }
    public void iniciar(String email, String ip) {
        lock();
        // IP primeiro: emails variados/desconhecidos não contornam proteção de iniciação.
        consumir("INICIAR_IP", ip, iniciarIpMax, iniciarJanela);
        consumir("INICIAR_EMAIL", email.trim().toLowerCase(Locale.ROOT), iniciarEmailMax, iniciarJanela);
    }
    public void verificarIp(String ip) { lock(); consumir("VERIFICAR_IP", ip, verificarIpMax, ipJanela); }
    public void verificarConta(UUID usuario) {
        lock(); permitido(estado("CONTA_FALHAS", chave("CONTA_FALHAS", usuario.toString())), CONTA_MAX);
    }
    public void falhaConta(UUID usuario) {
        lock(); consumir("CONTA_FALHAS", usuario.toString(), CONTA_MAX, CONTA_JANELA);
        verificarConta(usuario);
    }
    public void purge(Instant antes) {
        lock(); jdbc.update("DELETE FROM LimiteRecuperacaoSenha WHERE escopo <> 'MUTEX' AND expiraEm < ?", utc(antes));
    }
}