package com.perfumaria.service;

import com.perfumaria.dto.seguranca.*;
import com.perfumaria.dto.recuperacaosenha.*;
import com.perfumaria.exception.SegurancaException;
import com.perfumaria.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:seguranca-persistencia;DB_CLOSE_DELAY=-1")
@org.springframework.test.context.ActiveProfiles("test")
class SegurancaPersistenciaIntegrationTest {
    @Autowired PerguntasSegurancaService service;
    @Autowired RecuperacaoSenhaService recovery;
    @Autowired UsuarioRepository usuarios;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder senhas;
    @Autowired org.springframework.transaction.PlatformTransactionManager manager;
    @SpyBean RespostaSegurancaHasher hasher;
    private UUID id;
    private PerguntasSegurancaRequest conjunto(String prefixo) {
        return new PerguntasSegurancaRequest("admin123", List.of(new PerguntaSegurancaInput(1, prefixo + "1", "r1"),
            new PerguntaSegurancaInput(2, prefixo + "2", "r2"), new PerguntaSegurancaInput(3, prefixo + "3", "r3")));
    }
    @BeforeEach
    void setup() {
        jdbc.update("DELETE FROM RecuperacaoSenha"); jdbc.update("DELETE FROM PerguntaSegurancaUsuario");
        jdbc.update("DELETE FROM LimiteRecuperacaoSenha WHERE escopo <> 'MUTEX'");
        var usuario = usuarios.findByEmail("admin@perfumaria.com").orElseThrow(); id = usuario.getIdUsuario();
        usuario.setStatus(1); usuario.setVersaoAutenticacao(0); usuario.setSenha(senhas.encode("admin123")); usuarios.saveAndFlush(usuario);
    }
    @Test
    void falhaPersistirTerceiroParDesfazDeletesEPrimeirosInserts() {
        service.substituir(id, conjunto("antiga"));
        var antes = jdbc.queryForList("SELECT pergunta,respostaHash FROM PerguntaSegurancaUsuario ORDER BY ordem");
        doReturn("x".repeat(256)).when(hasher).hash("r3");
        assertThrows(DataIntegrityViolationException.class, () -> service.substituir(id, conjunto("nova")));
        assertEquals(antes, jdbc.queryForList("SELECT pergunta,respostaHash FROM PerguntaSegurancaUsuario ORDER BY ordem"));
        assertTrue(service.status(id).completo());
    }
    @Test
    void constraintsUuidFkOrdemUniqueEStatus0123() {
        assertEquals(0, service.status(id).quantidade());
        for (int ordem = 1; ordem <= 3; ordem++) {
            jdbc.update("INSERT INTO PerguntaSegurancaUsuario(fkUsuario,ordem,pergunta,respostaHash,criadoEm,atualizadoEm) VALUES(?,?,?, ?,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)", id, ordem, "p" + ordem, "fixture");
            assertEquals(ordem, service.status(id).quantidade()); assertEquals(ordem == 3, service.status(id).completo());
        }
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("INSERT INTO PerguntaSegurancaUsuario(fkUsuario,ordem,pergunta,respostaHash,criadoEm,atualizadoEm) VALUES(?,4,'p','h',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)", id));
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("INSERT INTO PerguntaSegurancaUsuario(fkUsuario,ordem,pergunta,respostaHash,criadoEm,atualizadoEm) VALUES(?,1,'p','h',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)", id));
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("INSERT INTO PerguntaSegurancaUsuario(fkUsuario,ordem,pergunta,respostaHash,criadoEm,atualizadoEm) VALUES(?,1,'p','h',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)", UUID.randomUUID()));
    }
    @Test
    void duasVerificacoesConcorrentesApenasUmaCapability() throws Exception {
        service.substituir(id, conjunto("p")); var desafio = recovery.iniciar("admin@perfumaria.com", "ip");
        var respostas = new VerificarRecuperacaoRequest(List.of(new RespostaRecuperacaoInput(1, "r1"), new RespostaRecuperacaoInput(2, "r2"), new RespostaRecuperacaoInput(3, "r3")));
        ExecutorService executor = Executors.newFixedThreadPool(2); CountDownLatch inicio = new CountDownLatch(1);
        Callable<Boolean> tentar = () -> {
            inicio.await();
            try { recovery.verificar(desafio.tokenDesafio(), respostas, "ip"); return true; }
            catch (SegurancaException e) { assertEquals(401, e.getStatus()); return false; }
        };
        try {
            var a = executor.submit(tentar); var b = executor.submit(tentar); inicio.countDown();
            assertNotEquals(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS));
        } finally { executor.shutdownNow(); }
    }

    @Test
    void purgeRemoveSoExpiradosPreservandoPerguntasQuotaAtivaEMutex() {
        service.substituir(id, conjunto("p")); recovery.iniciar("admin@perfumaria.com", "ip");
        var agora = java.time.Instant.now(); var clock = java.time.Clock.fixed(agora, java.time.ZoneOffset.UTC);
        jdbc.update("UPDATE RecuperacaoSenha SET expiraEm=?", java.time.LocalDateTime.ofInstant(agora.minus(java.time.Duration.ofDays(2)), java.time.ZoneOffset.UTC));
        jdbc.update("INSERT INTO LimiteRecuperacaoSenha(chaveHash,escopo,inicioJanela,expiraEm,contador) VALUES(?,'CONTA_FALHAS',?,?,5)", "a".repeat(64),
            java.time.LocalDateTime.ofInstant(agora, java.time.ZoneOffset.UTC), java.time.LocalDateTime.ofInstant(agora.plus(java.time.Duration.ofHours(8)), java.time.ZoneOffset.UTC));
        var limite = new RateLimitService(jdbc, clock, new com.perfumaria.config.GerenciadorTokenJwt(), java.util.Base64.getEncoder().encodeToString(new byte[32]));
        // Instância sem proxy só para purge; TransactionTemplate mantém lock no banco nesta chamada.
        new RecuperacaoPurgeService(jdbc, limite, clock, manager, java.time.Duration.ofDays(1)).purge();
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM RecuperacaoSenha", Integer.class));
        assertEquals(3, jdbc.queryForObject("SELECT COUNT(*) FROM PerguntaSegurancaUsuario", Integer.class));
        assertEquals(5, jdbc.queryForObject("SELECT contador FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM LimiteRecuperacaoSenha WHERE escopo='MUTEX'", Integer.class));
    }
}