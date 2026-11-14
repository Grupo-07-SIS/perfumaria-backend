package com.perfumaria.controller;

import com.fasterxml.jackson.databind.*;
import com.perfumaria.dto.recuperacaosenha.*;
import com.perfumaria.dto.seguranca.*;
import com.perfumaria.exception.SegurancaException;
import com.perfumaria.model.*;
import com.perfumaria.repository.*;
import com.perfumaria.service.*;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.*;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:seguranca-conta;DB_CLOSE_DELAY=-1", "cookie.secure=false", "recuperacao.iniciar-email-max=30", "recuperacao.iniciar-ip-max=100", "recuperacao.verificar-ip-max=100"})
@AutoConfigureMockMvc
@org.springframework.test.context.ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SegurancaContaIntegrationTest {
    private static final String URL = "/usuarios/me/perguntas-seguranca";
    private static final String REC = "/auth/recuperacao-senha/";
    private static final String EMAIL = "admin@perfumaria.com";
    private static final String EXATA = " Á, Silva. " + "á".repeat(80);
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired PerguntaSegurancaRepository perguntas;
    @Autowired RecuperacaoSenhaRepository recuperacoes;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder senhas;
    @Autowired RecuperacaoSenhaService recovery;
    @Autowired PerguntasSegurancaService seguranca;
    @Autowired MutableClock clock;
    @Autowired AuthService auth;
    private UUID id;
    private String jwt;

    @TestConfiguration
    static class Tempo {
        @Bean @Primary MutableClock testeClock() { return new MutableClock(); }
    }
    static class MutableClock extends Clock {
        private volatile Instant agora = Instant.parse("2026-11-14T12:00:00Z");
        void reset() { agora = Instant.parse("2026-11-14T12:00:00Z"); }
        void avancar(Duration duration) { agora = agora.plus(duration); }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return agora; }
    }
    @BeforeEach
    void preparar() throws Exception {
        clock.reset();
        jdbc.update("DELETE FROM RecuperacaoSenha");
        jdbc.update("DELETE FROM PerguntaSegurancaUsuario");
        jdbc.update("DELETE FROM LimiteRecuperacaoSenha WHERE escopo <> 'MUTEX'");
        Usuario usuario = usuarios.findByEmail(EMAIL).orElseThrow();
        id = usuario.getIdUsuario(); usuario.setSenha(senhas.encode("admin123"));
        usuario.setVersaoAutenticacao(0); usuario.setStatus(1); usuarios.saveAndFlush(usuario);
        jwt = login("admin123");
    }
    private String login(String senha) throws Exception {
        var response = mvc.perform(post("/auth/login").contentType("application/json")
                .content(json.writeValueAsString(Map.of("email", EMAIL, "senha", senha))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.usuario.versaoAutenticacao").doesNotExist())
            .andExpect(jsonPath("$.usuario.status").doesNotExist()).andReturn();
        return body(response).get("accessToken").asText();
    }
    private JsonNode body(MvcResult result) throws Exception { return json.readTree(result.getResponse().getContentAsString()); }
    private PerguntasSegurancaRequest conjunto() {
        return new PerguntasSegurancaRequest("admin123", List.of(new PerguntaSegurancaInput(1, "  Primeira?  ", EXATA),
            new PerguntaSegurancaInput(2, " Segunda? ", "Resposta. Dois "), new PerguntaSegurancaInput(3, "Terceira?", "Três!")));
    }
    private VerificarRecuperacaoRequest respostas(String primeira) {
        return new VerificarRecuperacaoRequest(List.of(new RespostaRecuperacaoInput(3, "Três!"),
            new RespostaRecuperacaoInput(1, primeira), new RespostaRecuperacaoInput(2, "Resposta. Dois ")));
    }
    private void cadastrar() { seguranca.substituir(id, conjunto()); }
    private DesafioRecuperacaoResponse iniciar() { return recovery.iniciar(EMAIL, "127.0.0.1"); }
    private AutorizacaoRecuperacaoResponse autorizar() {
        var desafio = iniciar(); return recovery.verificar(desafio.tokenDesafio(), respostas(EXATA), "127.0.0.1");
    }

    @Test
    void contratoCsrfComCookieRealEAtomicidade() throws Exception {
        mvc.perform(get(URL + "/status")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + jwt))
            .andExpect(status().isOk()).andExpect(jsonPath("$.quantidade").value(0)).andExpect(jsonPath("$.completo").value(false));
        mvc.perform(put(URL).cookie(new Cookie("authToken", jwt)).contentType("application/json").content(json.writeValueAsString(conjunto())))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.message").exists());
        var csrf = mvc.perform(get("/auth/csrf")).andExpect(status().isOk()).andExpect(cookie().exists("XSRF-TOKEN"))
            .andExpect(jsonPath("$.headerName").value("X-CSRF-TOKEN")).andReturn();
        Cookie cookie = csrf.getResponse().getCookie("XSRF-TOKEN");
        String token = body(csrf).get("token").asText();
        mvc.perform(put(URL).cookie(new Cookie("authToken", jwt), cookie).header("X-CSRF-TOKEN", token)
                .contentType("application/json").content(json.writeValueAsString(conjunto())))
            .andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(URL).header("Authorization", "Bearer " + jwt)).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].pergunta").value("Primeira?")).andExpect(jsonPath("$[0].resposta").doesNotExist())
            .andExpect(jsonPath("$[0].respostaHash").doesNotExist()).andExpect(header().string("Cache-Control", "no-store"));
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + jwt))
            .andExpect(jsonPath("$.quantidade").value(3)).andExpect(jsonPath("$.completo").value(true));
        var invalido = new PerguntasSegurancaRequest("admin123", List.of(conjunto().perguntas().get(0), conjunto().perguntas().get(1),
            new PerguntaSegurancaInput(3, " Nova? ", "  ")));
        assertThrows(SegurancaException.class, () -> seguranca.substituir(id, invalido));
        assertEquals("Terceira?", seguranca.listar(id).get(2).pergunta());
        assertThrows(SegurancaException.class, () -> seguranca.substituir(id, new PerguntasSegurancaRequest("errada", conjunto().perguntas())));
        var terceiro = perguntas.findByUsuarioIdUsuarioOrderByOrdem(id).get(2);
        perguntas.delete(terceiro);
        assertEquals(2, seguranca.status(id).quantidade()); assertFalse(seguranca.status(id).completo());
    }

    @Test
    void recoveryHttpCompletaSemJwtComCookieVelhoRevogaJwtENaoLoga() throws Exception {
        cadastrar();
        var inicio = mvc.perform(post(REC + "iniciar").cookie(new Cookie("authToken", "cookie-expirado"))
                .contentType("application/json").content(json.writeValueAsString(Map.of("email", EMAIL))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.tokenDesafio").exists()).andExpect(jsonPath("$.expiraEm").value("2026-11-14T12:10:00Z"))
            .andExpect(jsonPath("$.perguntas[0].ordem").value(1)).andExpect(cookie().doesNotExist("authToken")).andReturn();
        String desafio = body(inicio).get("tokenDesafio").asText();
        mvc.perform(post(REC + "redefinir").header("X-Recuperacao-Token", desafio).contentType("application/json")
            .content(json.writeValueAsString(new RedefinirSenhaRequest("nova12345", "nova12345"))))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + desafio)).andExpect(status().isUnauthorized());
        mvc.perform(post(REC + "verificar").header("X-Recuperacao-Token", jwt).contentType("application/json")
            .content(json.writeValueAsString(respostas(EXATA)))).andExpect(status().isUnauthorized());
        var verificar = mvc.perform(post(REC + "verificar").header("X-Recuperacao-Token", desafio)
                .contentType("application/json").content(json.writeValueAsString(respostas(EXATA))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.expiraEm").value("2026-11-14T12:05:00Z"))
            .andExpect(cookie().doesNotExist("authToken")).andExpect(jsonPath("$.accessToken").doesNotExist()).andReturn();
        String reset = body(verificar).get("tokenRedefinicao").asText();
        mvc.perform(post(REC + "verificar").header("X-Recuperacao-Token", reset).contentType("application/json")
            .content(json.writeValueAsString(respostas(EXATA)))).andExpect(status().isUnauthorized());
        mvc.perform(post(REC + "redefinir").cookie(new Cookie("authToken", "velho"))
                .header("X-Recuperacao-Token", reset).contentType("application/json")
                .content(json.writeValueAsString(new RedefinirSenhaRequest("nova12345", "nova12345"))))
            .andExpect(status().isNoContent()).andExpect(content().string(""))
            .andExpect(cookie().doesNotExist("authToken"));
        assertEquals(1, usuarios.findById(id).orElseThrow().getVersaoAutenticacao());
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + jwt)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType("application/json").content("{\"email\":\"admin@perfumaria.com\",\"senha\":\"admin123\"}"))
            .andExpect(status().isUnauthorized());
        String novo = login("nova12345");
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + novo)).andExpect(status().isOk());
        assertThrows(SegurancaException.class, () -> recovery.redefinir(reset, new RedefinirSenhaRequest("nova67890", "nova67890"), "127.0.0.1"));
        assertEquals(RecuperacaoSenha.Fase.CONSUMIDA, recuperacoes.findAll().get(0).getFase());
        assertNotEquals(desafio, jdbc.queryForObject("SELECT tokenDesafioHash FROM RecuperacaoSenha", String.class));
    }

    @Test
    void alterarSenhaAutenticadaRevogaCapabilitiesEJwtAnteriorSemPerderOrganizacao() throws Exception {
        cadastrar(); var reset = autorizar();
        var request = new com.perfumaria.dto.auth.AlterarSenhaRequestDTO();
        request.setSenhaAtual("admin123"); request.setNovaSenha("NovaSenha@123");
        var sessao = auth.alterarSenha(EMAIL, request);
        assertEquals(1, usuarios.findById(id).orElseThrow().getVersaoAutenticacao());
        assertNotNull(sessao.getUsuario().getIdOrganizacao());
        assertThrows(SegurancaException.class, () -> recovery.redefinir(reset.tokenRedefinicao(),
            new RedefinirSenhaRequest("nova12345", "nova12345"), "ip"));
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + jwt)).andExpect(status().isUnauthorized());
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + sessao.getAccessToken())).andExpect(status().isOk());
    }

    @Test
    void falhasPersistemJanela8hFixaENovoDesafioNaoBurla() {
        cadastrar();
        var desafio = iniciar();
        assertEquals(401, assertThrows(SegurancaException.class, () -> recovery.verificar(desafio.tokenDesafio(), respostas(EXATA + "x"), "ip")).getStatus());
        var inicio = jdbc.queryForObject("SELECT inicioJanela FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", java.sql.Timestamp.class);
        clock.avancar(Duration.ofHours(7));
        for (int i = 0; i < 3; i++) {
            var novo = iniciar();
            assertEquals(401, assertThrows(SegurancaException.class, () -> recovery.verificar(novo.tokenDesafio(), respostas(EXATA + "x"), "ip")).getStatus());
        }
        var quinto = iniciar();
        var erro = assertThrows(SegurancaException.class, () -> recovery.verificar(quinto.tokenDesafio(), respostas(EXATA + "x"), "ip"));
        assertEquals(429, erro.getStatus()); assertEquals(3600, erro.getRetryAfter());
        assertEquals(5, jdbc.queryForObject("SELECT contador FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", Integer.class));
        assertEquals(inicio, jdbc.queryForObject("SELECT inicioJanela FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", java.sql.Timestamp.class));
        assertEquals(429, assertThrows(SegurancaException.class, this::iniciar).getStatus());
        clock.avancar(Duration.ofHours(1));
        var liberado = iniciar();
        assertEquals(0, jdbc.queryForObject("SELECT contador FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", Integer.class));
        assertEquals(401, assertThrows(SegurancaException.class, () -> recovery.verificar(liberado.tokenDesafio(), respostas("errada"), "ip")).getStatus());
        assertEquals(1, jdbc.queryForObject("SELECT contador FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", Integer.class));
        assertEquals(clock.instant(), jdbc.queryForObject("SELECT inicioJanela FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", LocalDateTime.class).toInstant(ZoneOffset.UTC));
    }

    @Test
    void ttlFasesReusoEdicaoContaInativaEErrosGenericos() {
        assertEquals(401, assertThrows(SegurancaException.class, this::iniciar).getStatus());
        String mensagem = assertThrows(SegurancaException.class, this::iniciar).getMessage();
        assertEquals(mensagem, assertThrows(SegurancaException.class, () -> recovery.iniciar("ausente@teste.com", "ip")).getMessage());
        cadastrar();
        var desafio = iniciar(); clock.avancar(Duration.ofMinutes(10));
        assertThrows(SegurancaException.class, () -> recovery.verificar(desafio.tokenDesafio(), respostas(EXATA), "ip"));
        var reset = autorizar(); clock.avancar(Duration.ofMinutes(5));
        assertThrows(SegurancaException.class, () -> recovery.redefinir(reset.tokenRedefinicao(), new RedefinirSenhaRequest("nova12345", "nova12345"), "ip"));
        var antigo = autorizar(); seguranca.substituir(id, conjunto());
        assertThrows(SegurancaException.class, () -> recovery.redefinir(antigo.tokenRedefinicao(), new RedefinirSenhaRequest("nova12345", "nova12345"), "ip"));
        Usuario usuario = usuarios.findById(id).orElseThrow(); usuario.setStatus(0); usuarios.saveAndFlush(usuario);
        assertEquals(mensagem, assertThrows(SegurancaException.class, this::iniciar).getMessage());
    }

    @Test
    void limitesInicioPersistidosEHttpRetryAfter() throws Exception {
        for (int i = 0; i < 30; i++) assertThrows(SegurancaException.class, () -> recovery.iniciar("ausente@teste.com", "ip"));
        var erro = assertThrows(SegurancaException.class, () -> recovery.iniciar("ausente@teste.com", "ip"));
        assertEquals(429, erro.getStatus()); assertEquals(900, erro.getRetryAfter());
        mvc.perform(post(REC + "iniciar").contentType("application/json").content("{\"email\":\"ausente@teste.com\"}"))
            .andExpect(status().isTooManyRequests()).andExpect(header().string("Retry-After", "900")).andExpect(jsonPath("$.message").exists());
        clock.avancar(Duration.ofMinutes(15));
        assertEquals(401, assertThrows(SegurancaException.class, () -> recovery.iniciar("ausente@teste.com", "ip")).getStatus());
    }

    @Test
    void somenteMetodosPublicosCorretosEOrigemRestrita() throws Exception {
        mvc.perform(get("/auth/login")).andExpect(status().isUnauthorized());
        mvc.perform(get("/auth/recuperacao-senha/iniciar")).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/futuro-admin")).andExpect(status().isUnauthorized());
        mvc.perform(get(URL).header("Origin", "https://evil.example")).andExpect(status().isForbidden());
        mvc.perform(options(REC + "verificar").header("Origin", "http://localhost:5173")
            .header("Access-Control-Request-Method", "POST").header("Access-Control-Request-Headers", "X-Recuperacao-Token"))
            .andExpect(status().isOk());
        mvc.perform(post(REC + "iniciar").contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
    }

    @Test
    void falhasConcorrentesNaoPerdemIncrementosEUsamLeiturasCorrentes() throws Exception {
        var transacao = RecuperacaoSenhaService.class.getAnnotation(org.springframework.transaction.annotation.Transactional.class);
        assertEquals(org.springframework.transaction.annotation.Isolation.READ_COMMITTED, transacao.isolation());
        cadastrar(); var desafio = iniciar();
        ExecutorService executor = Executors.newFixedThreadPool(5);
        CountDownLatch largada = new CountDownLatch(1);
        List<Future<Integer>> resultados = new ArrayList<>();
        try {
            for (int i = 0; i < 5; i++) resultados.add(executor.submit(() -> {
                largada.await();
                try {
                    recovery.verificar(desafio.tokenDesafio(), respostas(EXATA + "errada"), "ip-concorrente");
                    return 200;
                } catch (SegurancaException erro) { return erro.getStatus(); }
            }));
            largada.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (var resultado : resultados) statuses.add(resultado.get(30, TimeUnit.SECONDS));
            assertEquals(4, Collections.frequency(statuses, 401));
            assertEquals(1, Collections.frequency(statuses, 429));
            assertEquals(5, jdbc.queryForObject("SELECT contador FROM LimiteRecuperacaoSenha WHERE escopo='CONTA_FALHAS'", Integer.class));
            assertEquals(429, assertThrows(SegurancaException.class, this::iniciar).getStatus());
        } finally { executor.shutdownNow(); }
    }

    @Test
    void doisResetsConcorrentesApenasUmSucesso() throws Exception {
        cadastrar(); var reset = autorizar();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch largada = new CountDownLatch(1);
        Callable<Boolean> tentativa = () -> {
            largada.await();
            try { recovery.redefinir(reset.tokenRedefinicao(), new RedefinirSenhaRequest("nova12345", "nova12345"), "ip"); return true; }
            catch (SegurancaException e) { assertEquals(401, e.getStatus()); return false; }
        };
        try {
            var a = executor.submit(tentativa); var b = executor.submit(tentativa); largada.countDown();
            assertNotEquals(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS));
            assertEquals(1, usuarios.findById(id).orElseThrow().getVersaoAutenticacao());
        } finally { executor.shutdownNow(); }
    }

    @Test
    void funcionarioSomentePropriaContaEInativoNaoAutentica() throws Exception {
        UUID outroId = UUID.randomUUID();
        jdbc.update("INSERT INTO Usuario(idUsuario,nome,email,senha,fkTipoUsuario,status,fkOrganizacao) SELECT ?, 'Teste', 'func@teste.com', ?, t.idTipoUsuario,1,o.idOrganizacao FROM TipoUsuario t JOIN Organizacao o ON o.nome='Perfumaria Central' WHERE t.funcao='Funcionario'", outroId, senhas.encode("func12345"));
        var login = mvc.perform(post("/auth/login").contentType("application/json")
            .content("{\"email\":\"func@teste.com\",\"senha\":\"func12345\"}")).andExpect(status().isOk()).andReturn();
        String funcJwt = body(login).get("accessToken").asText();
        var csrf = mvc.perform(get("/auth/csrf")).andExpect(status().isOk()).andReturn();
        Map<String, Object> payload = new HashMap<>(); payload.put("senhaAtual", "func12345");
        payload.put("perguntas", conjunto().perguntas()); payload.put("idUsuario", id); payload.put("email", EMAIL);
        mvc.perform(put(URL).header("Authorization", "Bearer " + funcJwt)
                .cookie(csrf.getResponse().getCookie("XSRF-TOKEN")).header("X-CSRF-TOKEN", body(csrf).get("token").asText())
                .contentType("application/json").content(json.writeValueAsString(payload)))
            .andExpect(status().isNoContent());
        assertTrue(seguranca.status(outroId).completo()); assertFalse(seguranca.status(id).completo());
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + funcJwt)).andExpect(status().isOk());
        jdbc.update("UPDATE Usuario SET status=0 WHERE idUsuario=?", outroId);
        mvc.perform(get(URL + "/status").header("Authorization", "Bearer " + funcJwt)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType("application/json")
            .content("{\"email\":\"func@teste.com\",\"senha\":\"func12345\"}")).andExpect(status().isUnauthorized());
    }
}