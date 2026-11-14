package com.perfumaria.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração do {@link FuncionariosController} contra o contexto completo
 * do Spring Boot, incluindo a {@code SecurityFilterChain} JWT, o
 * {@link com.perfumaria.service.FuncionarioService} real e o banco H2 carregado
 * de {@code datah2.sql}.
 *
 * <p>Cobre os cenários do CSV de Funcionários (CT-FUNCIONARIOS-*) que dependem
 * da camada de segurança (401 com token ausente/inválido) e os fluxos completos
 * de integração entre cria/lista/atualiza/remove + busca por id.</p>
 *
 * <p>Login executado em {@link #login()} via {@code admin@perfumaria.com / admin123}
 * para obter o JWT e enviá-lo como {@code Authorization: Bearer ...}.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("FuncionariosController - Testes de Integração")
class FuncionariosControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private String tokenValido;

    private static final String EMAIL_ADMIN = "admin@perfumaria.com";
    private static final String SENHA_ADMIN = "admin123";

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        tokenValido = login();
    }

    /** Faz login com o admin e devolve o accessToken. */
    private String login() throws Exception {
        return login(EMAIL_ADMIN, SENHA_ADMIN);
    }

    private String login(String email, String senha) throws Exception {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail(email);
        dto.setSenha(senha);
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

    /** Builda um request usando email único para evitar EmailDuplicado. */
    private FuncionarioRequestDTO buildRequestUnico(String prefixoNome) {
        FuncionarioRequestDTO req = new FuncionarioRequestDTO();
        req.setNome(prefixoNome);
        req.setEmail(prefixoNome.toLowerCase().replaceAll("\\s+", "")
                + UUID.randomUUID().toString().substring(0, 6) + "@perfumaria.com");
        req.setSenha("SenhaForte12!");
        req.setFkTipoUsuario(2L);   // Vendedor
        req.setFkOrganizacao(1L);   // Perfumaria Central
        return req;
    }

    @Test
    void rejeitaSenhaFracaComErroNoCampo() throws Exception {
        FuncionarioRequestDTO request = buildRequestUnico("Senha fraca");
        request.setSenha("12345");
        mockMvc.perform(post("/funcionarios").header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.senha").exists());
    }

    @Test
    void rejeitaEmailExistenteComMaiusculas() throws Exception {
        FuncionarioRequestDTO request = buildRequestUnico("Duplicado");
        request.setEmail(" ADMIN@PERFUMARIA.COM ");
        mockMvc.perform(post("/funcionarios").header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.fields.email").exists());
    }

    /** Cria um funcionário via API e devolve o id retornado. */
    private UUID criarFuncionarioRetornandoId(String prefixoNome) throws Exception {
        FuncionarioRequestDTO req = buildRequestUnico(prefixoNome);
        return criarFuncionarioRetornandoId(req);
    }

    private UUID criarFuncionarioRetornandoId(FuncionarioRequestDTO req) throws Exception {
        MvcResult result = mockMvc.perform(post("/funcionarios")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(body.get("id").asText());
    }

        @Test
        @org.springframework.transaction.annotation.Transactional
        void administradorNormalNaoPodeExcluirOuEditarDono() throws Exception {
        FuncionarioRequestDTO request = buildRequestUnico("Admin normal");
        request.setFkTipoUsuario(1L);
        criarFuncionarioRetornandoId(request);
        String tokenNormal = login(request.getEmail(), request.getSenha());
        MvcResult dono = mockMvc.perform(get("/funcionarios").param("nome", "Administrador")
                .header(HttpHeaders.AUTHORIZATION, bearer()))
            .andExpect(status().isOk()).andReturn();
        UUID donoId = UUID.fromString(objectMapper.readTree(dono.getResponse().getContentAsString()).get(0).get("id").asText());
        mockMvc.perform(get("/funcionarios/{id}", donoId).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenNormal))
            .andExpect(status().isOk()).andExpect(jsonPath("$.donoOrganizacao").value(true));
        mockMvc.perform(delete("/funcionarios/{id}", donoId).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenNormal))
            .andExpect(status().isForbidden());
        FuncionarioRequestDTO edit = buildRequestUnico("Nome alterado");
        edit.setEmail(EMAIL_ADMIN);
        edit.setFkTipoUsuario(1L);
        mockMvc.perform(put("/funcionarios/{id}", donoId).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenNormal)
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(edit)))
            .andExpect(status().isForbidden());
        }

        @Test
        @org.springframework.transaction.annotation.Transactional
        void donoPodeExcluirAdministradorNormal() throws Exception {
        FuncionarioRequestDTO request = buildRequestUnico("Admin removivel");
        request.setFkTipoUsuario(1L);
        UUID id = criarFuncionarioRetornandoId(request);
        mockMvc.perform(get("/funcionarios/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.donoOrganizacao").value(false));
        mockMvc.perform(delete("/funcionarios/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer()))
            .andExpect(status().isNoContent());
        mockMvc.perform(get("/funcionarios/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer()))
            .andExpect(status().isNotFound());
        }

        @Test
        @org.springframework.transaction.annotation.Transactional
        void donoNaoPodeRebaixarSeuProprioCargo() throws Exception {
        MvcResult result = mockMvc.perform(get("/funcionarios").param("nome", "Administrador")
                .header(HttpHeaders.AUTHORIZATION, bearer()))
            .andExpect(status().isOk()).andReturn();
        UUID id = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get(0).get("id").asText());
        FuncionarioRequestDTO request = buildRequestUnico("Administrador");
        request.setEmail(EMAIL_ADMIN);
        request.setSenha(null);
        mockMvc.perform(put("/funcionarios/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
        }

            @Test
            @org.springframework.transaction.annotation.Transactional
            void donoVeTodosEAdministradorNormalVeSomenteFuncionariosInclusiveNaBusca() throws Exception {
            FuncionarioRequestDTO request = buildRequestUnico("Admin visibilidade");
            request.setFkTipoUsuario(1L);
            UUID idNormal = criarFuncionarioRetornandoId(request);
            String tokenNormal = login(request.getEmail(), request.getSenha());
            mockMvc.perform(get("/funcionarios").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.donoOrganizacao == true)]").isNotEmpty())
                .andExpect(jsonPath("$[?(@.id == '" + idNormal + "')]").isNotEmpty())
                .andExpect(jsonPath("$[?(@.fkTipoUsuario == 2)]").isNotEmpty());
            mockMvc.perform(get("/funcionarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenNormal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.fkTipoUsuario == 1)]").isEmpty())
                .andExpect(jsonPath("$[?(@.fkTipoUsuario == 2)]").isNotEmpty());
            mockMvc.perform(get("/funcionarios").param("busca", "Admin")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenNormal))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
            }

            // ============================================================
            // GET /funcionarios — autenticação
    // ============================================================
    @Nested
    @DisplayName("GET /funcionarios")
    class ListarFuncionarios {

        @Test
        @DisplayName("CT-FUNCIONARIOS-001: 200 com lista quando autenticado")
        void deveRetornar200ComListaQuandoAutenticado() throws Exception {
            mockMvc.perform(get("/funcionarios")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
        }

        @Test
        @DisplayName("deve buscar por trecho do nome sem diferenciar maiusculas e minusculas")
        void deveBuscarPorNome() throws Exception {
            UUID id = criarFuncionarioRetornandoId("BuscaNomeParcial");

            mockMvc.perform(get("/funcionarios")
                    .param("nome", "nOmEpAr")
                    .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.hasItem(id.toString())))
                .andExpect(jsonPath("$[*].nome")
                    .value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.containsStringIgnoringCase("nomepar"))));
        }

        @Test
        @DisplayName("busca encontra funcionário por nome")
        void deveBuscarPorNomeComParametroUnificado() throws Exception {
            FuncionarioRequestDTO request = buildRequestUnico("BuscaFunc");
            UUID id = criarFuncionarioRetornandoId(request);

            assertBuscaRetornaSomenteFuncionario("buscafunc", id);
        }

        @Test
        @DisplayName("busca encontra funcionário por email")
        void deveBuscarPorEmailComParametroUnificado() throws Exception {
            FuncionarioRequestDTO request = buildRequestUnico("FuncionarioEmailNeutro");
            String termo = UUID.randomUUID().toString().substring(0, 8);
            request.setEmail("funcionario." + termo + "@perfumaria.com");
            UUID id = criarFuncionarioRetornandoId(request);

            assertBuscaRetornaSomenteFuncionario(termo.toUpperCase(), id);
        }

        @Test
        @DisplayName("busca encontra funcionários por função do tipo de usuário")
        void deveBuscarPorFuncaoDoTipoUsuario() throws Exception {
            criarFuncionarioRetornandoId("FuncionarioPorFuncao");

            mockMvc.perform(get("/funcionarios")
                            .param("busca", "FUNCIONARIO")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isNotEmpty())
                    .andExpect(jsonPath("$[*].tipoUsuarioNome")
                            .value(org.hamcrest.Matchers.everyItem(
                                    org.hamcrest.Matchers.containsStringIgnoringCase("funcionario"))));
        }

        private void assertBuscaRetornaSomenteFuncionario(String busca, UUID id) throws Exception {
            mockMvc.perform(get("/funcionarios")
                            .param("busca", busca)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(id.toString()));
        }

        @Test
        @DisplayName("deve listar todos quando nome estiver vazio")
        void deveListarTodosQuandoNomeVazio() throws Exception {
            UUID id = criarFuncionarioRetornandoId("NomeVazio");

            mockMvc.perform(get("/funcionarios")
                    .param("nome", "")
                    .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.hasItem(id.toString())));
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-003: 401 sem header de autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(get("/funcionarios"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-004: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/funcionarios")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token-fake-invalido"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // GET /funcionarios/{id} — autenticação + integração
    // ============================================================
    @Nested
    @DisplayName("GET /funcionarios/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("CT-FUNCIONARIOS-018: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(get("/funcionarios/{id}", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-019: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/funcionarios/{id}", UUID.randomUUID())
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token-fake"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-017: 404 quando funcionário não existe")
        void deveRetornar404QuandoNaoExiste() throws Exception {
            mockMvc.perform(get("/funcionarios/{id}", UUID.randomUUID())
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }
    }

    // ============================================================
    // POST /funcionarios — autenticação
    // ============================================================
    @Nested
    @DisplayName("POST /funcionarios")
    class CriarFuncionario {

        @Test
        @DisplayName("CT-FUNCIONARIOS-008: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // PUT /funcionarios/{id} — autenticação
    // ============================================================
    @Nested
    @DisplayName("PUT /funcionarios/{id}")
    class AtualizarFuncionario {

        @Test
        @DisplayName("CT-FUNCIONARIOS-024: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(put("/funcionarios/{id}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // DELETE /funcionarios/{id} — autenticação
    // ============================================================
    @Nested
    @DisplayName("DELETE /funcionarios/{id}")
    class RemoverFuncionario {

        @Test
        @DisplayName("CT-FUNCIONARIOS-033: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(delete("/funcionarios/{id}", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-034: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(delete("/funcionarios/{id}", UUID.randomUUID())
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token-fake"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // Fluxos completos de integração
    // ============================================================
    @Nested
    @DisplayName("Fluxos completos")
    class FluxosCompletos {

        @Test
        @DisplayName("CT-FUNCIONARIOS-037: funcionário criado consta na listagem")
        void funcionarioCriadoConstaNaListagem() throws Exception {
            // Arrange + Act
            UUID id = criarFuncionarioRetornandoId("IntList");

            // Assert
            MvcResult listResult = mockMvc.perform(get("/funcionarios")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(listResult.getResponse().getContentAsString().contains(id.toString()),
                    "Funcionário recém-criado deveria aparecer na listagem");
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-038: funcionário criado retornado em GET /{id}")
        void funcionarioCriadoRetornadoNaBuscaPorId() throws Exception {
            // Arrange
            UUID id = criarFuncionarioRetornandoId("BuscaPorId");

            // Act + Assert
            mockMvc.perform(get("/funcionarios/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString()));
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-039: dados atualizados refletem na consulta por id")
        void atualizacaoRefleteNaConsulta() throws Exception {
            // Arrange
            UUID id = criarFuncionarioRetornandoId("AntesUpd");
            FuncionarioRequestDTO update = buildRequestUnico("DepoisUpd");

            // Act
            mockMvc.perform(put("/funcionarios/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk());

            // Assert
            mockMvc.perform(get("/funcionarios/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value(update.getNome()))
                    .andExpect(jsonPath("$.email").value(update.getEmail()));
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-036/040: funcionário removido retorna 404 ao consultar")
        void funcionarioRemovidoRetorna404NaConsulta() throws Exception {
            // Arrange
            UUID id = criarFuncionarioRetornandoId("RemBusca");

            // Act
            mockMvc.perform(delete("/funcionarios/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            // Assert
            mockMvc.perform(get("/funcionarios/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-041: funcionário removido não consta mais na listagem")
        void funcionarioRemovidoNaoConstaNaListagem() throws Exception {
            // Arrange
            UUID id = criarFuncionarioRetornandoId("RemList");

            // Act
            mockMvc.perform(delete("/funcionarios/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            // Assert
            MvcResult listResult = mockMvc.perform(get("/funcionarios")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(!listResult.getResponse().getContentAsString().contains(id.toString()),
                    "Funcionário removido não deveria mais constar na listagem");
        }
    }
}
