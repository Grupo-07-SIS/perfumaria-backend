package com.perfumaria.service;

import com.perfumaria.config.GerenciadorTokenJwt;
import com.perfumaria.exception.SegurancaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.util.ReflectionTestUtils;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class RateLimitPersistenciaTest {
    @TempDir Path dir;
    static class Tempo extends Clock {
        Instant agora = Instant.parse("2026-11-14T12:00:00Z");
        @Override public Instant instant() { return agora; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
    }
    private JdbcTemplate banco() {
        var ds = new DriverManagerDataSource("jdbc:h2:file:" + dir.resolve("limites"), "sa", "");
        return new JdbcTemplate(ds);
    }
    private RateLimitService instancia(JdbcTemplate jdbc, Clock clock) {
        var service = new RateLimitService(jdbc, clock, new GerenciadorTokenJwt(), Base64.getEncoder().encodeToString(new byte[32]));
        ReflectionTestUtils.setField(service, "iniciarEmailMax", 2);
        ReflectionTestUtils.setField(service, "iniciarIpMax", 3);
        ReflectionTestUtils.setField(service, "verificarIpMax", 2);
        ReflectionTestUtils.setField(service, "iniciarJanela", Duration.ofMinutes(15));
        ReflectionTestUtils.setField(service, "ipJanela", Duration.ofMinutes(15));
        return service;
    }
    private void schema(JdbcTemplate jdbc) {
        jdbc.execute("CREATE TABLE LimiteRecuperacaoSenha(chaveHash CHAR(64),escopo VARCHAR(32),inicioJanela TIMESTAMP,expiraEm TIMESTAMP,contador INT,bloqueadoAte TIMESTAMP,PRIMARY KEY(chaveHash,escopo))");
        jdbc.update("INSERT INTO LimiteRecuperacaoSenha VALUES(?,'MUTEX',CURRENT_TIMESTAMP,TIMESTAMP '9999-01-01 00:00:00',0,NULL)", "0".repeat(64));
    }
    @Test
    void reinicioMantemFalhasEExatamente8hZeraSemJanelaDeslizante() {
        var jdbc = banco(); schema(jdbc); var clock = new Tempo(); UUID usuario = UUID.randomUUID();
        var primeiraInstancia = instancia(jdbc, clock);
        for (int i = 0; i < 4; i++) primeiraInstancia.falhaConta(usuario);
        Instant inicio = jdbc.queryForObject("SELECT inicioJanela FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", LocalDateTime.class).toInstant(ZoneOffset.UTC);
        // H2 file fecha entre conexões. Nova datasource/serviço simulam restart, sem estado em memória compartilhado.
        var reiniciado = instancia(banco(), clock); clock.agora = clock.agora.plus(Duration.ofHours(7));
        var erro = assertThrows(SegurancaException.class, () -> reiniciado.falhaConta(usuario));
        assertEquals(429, erro.getStatus()); assertEquals(3600, erro.getRetryAfter());
        assertEquals(5, banco().queryForObject("SELECT contador FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", Integer.class));
        assertEquals(inicio, banco().queryForObject("SELECT inicioJanela FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", LocalDateTime.class).toInstant(ZoneOffset.UTC));
        clock.agora = clock.agora.plus(Duration.ofHours(1)); reiniciado.verificarConta(usuario);
        assertEquals(0, banco().queryForObject("SELECT contador FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", Integer.class));
        clock.agora = clock.agora.plus(Duration.ofMinutes(3)); reiniciado.falhaConta(usuario);
        assertEquals(clock.instant(), banco().queryForObject("SELECT inicioJanela FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", LocalDateTime.class).toInstant(ZoneOffset.UTC));
    }
    @Test
    void limitesIpEInicioIndependentesPersistentesSemDadosClaros() {
        var jdbc = banco(); schema(jdbc); var clock = new Tempo(); var service = instancia(jdbc, clock);
        service.iniciar("Email@teste.com", "192.0.2.1"); clock.agora = clock.agora.plus(Duration.ofMinutes(14));
        service.iniciar("email@teste.com", "192.0.2.1");
        var reiniciado = instancia(banco(), clock);
        assertEquals(60, assertThrows(SegurancaException.class, () -> reiniciado.iniciar("EMAIL@teste.com", "192.0.2.2")).getRetryAfter());
        service.iniciar("outro@teste.com", "192.0.2.1");
        assertEquals(429, assertThrows(SegurancaException.class, () -> service.iniciar("terceiro@teste.com", "192.0.2.1")).getStatus());
        service.verificarIp("192.0.2.1"); service.verificarIp("192.0.2.1");
        assertEquals(429, assertThrows(SegurancaException.class, () -> service.verificarIp("192.0.2.1")).getStatus());
        assertTrue(jdbc.queryForList("SELECT chaveHash FROM LimiteRecuperacaoSenha", String.class).stream().allMatch(s -> s.matches("[a-f0-9]{64}")));
        clock.agora = clock.agora.plus(Duration.ofMinutes(1)); service.iniciar("email@teste.com", "192.0.2.1");
    }
}