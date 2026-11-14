package com.perfumaria.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.organizacao.OrganizacaoRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração do {@link OrganizacaoController}.
 *
 * <p>Sobe o contexto Spring Boot completo (SecurityFilterChain JWT,
 * {@link com.perfumaria.service.OrganizacaoService} real, repositório JPA
 * e H2 carregado por {@code datah2.sql}). Cobre os cenários
 * CT-ORGANIZACOES-001 a CT-ORGANIZACOES-020.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("OrganizacoesController - Testes de Integração")
class OrganizacoesControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private String tokenValido;

    private static final String EMAIL_ADMIN = "admin@perfumaria.com";
    private static final String SENHA_ADMIN = "admin123";
    private static final long ID_ORG_EXISTENTE = 1L;
    private static final long ID_ORG_INEXISTENTE = 999999L;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).apply(springSecurity()).build();
        tokenValido = login();
    }

    private String login() throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail(EMAIL_ADMIN);
        dto.setSenha(SENHA_ADMIN);
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        String token = body.get("accessToken").asText();
        assertNotNull(token);
        assertTrue(token.length() > 20);
        return token;
    }

    private String bearer() {
        return "Bearer " + tokenValido;
    }

    private OrganizacaoRequestDTO buildRequest(Integer limite) {
        OrganizacaoRequestDTO req = new OrganizacaoRequestDTO();
        req.setNome("Perfumaria Central");
        req.setLimite(limite);
        return req;
    }

    private Integer lerLimiteAtual() throws Exception {
        MvcResult result = mockMvc.perform(get("/organizacoes/{id}", ID_ORG_EXISTENTE)
                        .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("limite").asInt();
    }

    // ============================================================
    // GET /organizacoes/{id}
    // ============================================================
    @Nested
    @DisplayName("GET /organizacoes/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("CT-ORGANIZACOES-001: 200 e retorna organização por ID válido")
        void deveRetornar200ComOrganizacaoPorIdValido() throws Exception {
            mockMvc.perform(get("/organizacoes/{id}", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.idOrganizacao").value(ID_ORG_EXISTENTE))
                    .andExpect(jsonPath("$.nome").isString())
                    .andExpect(jsonPath("$.limite").isNumber());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-002: 404 quando organização não existe")
        void deveRetornar404QuandoIdInexistente() throws Exception {
            mockMvc.perform(get("/organizacoes/{id}", ID_ORG_INEXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-003: 401 sem autenticação")
        void deveRetornar401SemToken() throws Exception {
            mockMvc.perform(get("/organizacoes/{id}", ID_ORG_EXISTENTE))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-004: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/organizacoes/{id}", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido.aqui"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-005: 401 com token expirado")
        void deveRetornar401ComTokenExpirado() throws Exception {
            // Token JWT estruturalmente válido mas com assinatura/expiração inválidas
            String tokenExpirado = "Bearer eyJhbGciOiJIUzI1NiJ9."
                    + "eyJzdWIiOiJhZG1pbkBwZXJmdW1hcmlhLmNvbSIsImlhdCI6MTYwMDAwMDAwMCwiZXhwIjoxNjAwMDAwMDAxfQ."
                    + "assinatura_invalida";
            mockMvc.perform(get("/organizacoes/{id}", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, tokenExpirado))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-006: 400 com ID em formato inválido")
        void deveRetornar400ParaIdInvalido() throws Exception {
            mockMvc.perform(get("/organizacoes/id-invalido")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-007: resposta segue contrato OrganizacaoResponseDTO")
        void deveValidarContratoResposta() throws Exception {
            mockMvc.perform(get("/organizacoes/{id}", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.idOrganizacao").exists())
                    .andExpect(jsonPath("$.nome").exists())
                    .andExpect(jsonPath("$.limite").exists())
                    .andExpect(jsonPath("$.campoInexistente").doesNotExist());
        }
    }

    // ============================================================
    // PATCH /organizacoes/{id}/limite
    // ============================================================
    @Nested
    @DisplayName("PATCH /organizacoes/{id}/limite")
    class AtualizarLimite {

        @Test
        @DisplayName("CT-ORGANIZACOES-008: 200 atualiza limite com dados válidos")
        void deveAtualizarLimiteComDadosValidos() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(500);

            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.idOrganizacao").value(ID_ORG_EXISTENTE))
                    .andExpect(jsonPath("$.limite").value(500));
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-009: 404 ao atualizar organização inexistente")
        void deveRetornar404ParaOrganizacaoInexistente() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(100);

            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_INEXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-010: 401 sem autenticação")
        void deveRetornar401SemToken() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(100);

            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-011: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(100);

            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-012: 401 com token expirado")
        void deveRetornar401ComTokenExpirado() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(100);
            String tokenExpirado = "Bearer eyJhbGciOiJIUzI1NiJ9."
                    + "eyJzdWIiOiJhZG1pbkBwZXJmdW1hcmlhLmNvbSIsImlhdCI6MTYwMDAwMDAwMCwiZXhwIjoxNjAwMDAwMDAxfQ."
                    + "assinatura_invalida";

            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, tokenExpirado)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-013: 400 com corpo da requisição vazio")
        void deveRetornar400ComCorpoVazio() throws Exception {
            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-014: 400 com campo obrigatório (limite) ausente")
        void deveRetornar400SemCampoObrigatorio() throws Exception {
            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-015: 400 com valor de limite inválido (negativo)")
        void deveRetornar400ComLimiteNegativo() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(-10);

            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-015: 400 com valor de limite zero")
        void deveRetornar400ComLimiteZero() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(0);

            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-015: 400 com formato inválido (string em limite)")
        void deveRetornar400ComFormatoInvalido() throws Exception {
            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"limite\": \"texto\"}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-016: 400 com ID em formato inválido")
        void deveRetornar400ParaIdInvalido() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(100);

            mockMvc.perform(patch("/organizacoes/id-invalido/limite")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-017: 400 com JSON malformado")
        void deveRetornar400ComJsonMalformado() throws Exception {
            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{limite: invalido"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-018: resposta segue contrato OrganizacaoResponseDTO")
        void deveValidarContratoRespostaAtualizacao() throws Exception {
            OrganizacaoRequestDTO req = buildRequest(123);

            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.idOrganizacao").isNumber())
                    .andExpect(jsonPath("$.nome").isString())
                    .andExpect(jsonPath("$.limite").value(123))
                    .andExpect(jsonPath("$.campoInexistente").doesNotExist());
        }
    }

    // ============================================================
    // Fluxos completos de integração
    // ============================================================
    @Nested
    @DisplayName("Fluxos completos")
    class FluxosCompletos {

        @Test
        @DisplayName("CT-ORGANIZACOES-019: atualização persiste e reflete na consulta por id")
        void atualizacaoRefleteNaConsulta() throws Exception {
            // Arrange
            int novoLimite = 777;
            OrganizacaoRequestDTO req = buildRequest(novoLimite);

            // Act
            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk());

            // Assert
            mockMvc.perform(get("/organizacoes/{id}", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.idOrganizacao").value(ID_ORG_EXISTENTE))
                    .andExpect(jsonPath("$.limite").value(novoLimite));
        }

        @Test
        @DisplayName("CT-ORGANIZACOES-020: atualização inválida não altera limite atual")
        void atualizacaoInvalidaNaoAlteraLimite() throws Exception {
            // Arrange: garante um valor conhecido antes do teste
            int limiteInicial = 321;
            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(buildRequest(limiteInicial))))
                    .andExpect(status().isOk());

            Integer antes = lerLimiteAtual();

            // Act: tenta atualizar com payload inválido (limite negativo)
            mockMvc.perform(patch("/organizacoes/{id}/limite", ID_ORG_EXISTENTE)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(buildRequest(-1))))
                    .andExpect(status().isBadRequest());

            // Assert: valor permanece igual ao anterior
            Integer depois = lerLimiteAtual();
            assertTrue(antes.equals(depois),
                    "Limite não deveria mudar após requisição inválida (antes=" + antes
                            + ", depois=" + depois + ")");
        }
    }
}
