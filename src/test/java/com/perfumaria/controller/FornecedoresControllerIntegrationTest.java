package com.perfumaria.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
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
 * Testes de integração do {@link FornecedoresController} contra o contexto completo
 * do Spring Boot, incluindo a {@code SecurityFilterChain} JWT, o
 * {@link com.perfumaria.service.FornecedorService} real e o banco H2 carregado
 * de {@code datah2.sql}.
 *
 * <p>Cobre os cenários do CSV de Fornecedores (CT-FORNECEDORES-*) que dependem
 * da camada de segurança (401 com token ausente/inválido) e os fluxos completos
 * de integração entre cria/lista/atualiza/remove + busca por id.</p>
 *
 * <p>Login executado em {@link #login()} via {@code admin@perfumaria.com / admin123}
 * para obter o JWT e enviá-lo como {@code Authorization: Bearer ...}.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("FornecedoresController - Testes de Integração")
class FornecedoresControllerIntegrationTest {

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

    /** Builda um request usando email único para evitar EmailDuplicado. */
    private FornecedorRequestDTO buildRequestUnico(String prefixoNome) {
        FornecedorRequestDTO req = new FornecedorRequestDTO();
        req.setNome(prefixoNome);
        req.setCnpj(String.format("%014d", Math.abs(UUID.randomUUID().getMostSignificantBits()) % 100000000000000L));
        req.setTelefone("11" + String.format("%09d", java.util.concurrent.ThreadLocalRandom.current().nextLong(1000000000L)));
        req.setEmail(prefixoNome.toLowerCase().replaceAll("\\s+", "")
                + UUID.randomUUID().toString().substring(0, 6) + "@fornecedor.com");
        req.setFkOrganizacao(1L);   // Perfumaria Central
        return req;
    }

    /** Cria um fornecedor via API e devolve o id retornado. */
    private Long criarFornecedorRetornandoId(String prefixoNome) throws Exception {
        FornecedorRequestDTO req = buildRequestUnico(prefixoNome);
        return criarFornecedorRetornandoId(req);
    }

    private Long criarFornecedorRetornandoId(FornecedorRequestDTO req) throws Exception {
        MvcResult result = mockMvc.perform(post("/fornecedores")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.telefone").value(req.getTelefone()))
            .andExpect(jsonPath("$.numero").doesNotExist())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

        @Test
        void rejeitaTelefoneDuplicadoMesmoComMascara() throws Exception {
        FornecedorRequestDTO original = buildRequestUnico("Contato original");
        Long id = criarFornecedorRetornandoId(original);
        FornecedorRequestDTO duplicate = buildRequestUnico("Contato repetido");
        String phone = original.getTelefone();
        duplicate.setTelefone("(" + phone.substring(0, 2) + ") " + phone.substring(2, 7) + "-" + phone.substring(7));
        mockMvc.perform(post("/fornecedores").header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(duplicate)))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.fields.telefone").exists());
        mockMvc.perform(put("/fornecedores/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(original)))
            .andExpect(status().isOk());
        }

        // ============================================================
        // GET /fornecedores — autenticação
    // ============================================================
    @Nested
    @DisplayName("GET /fornecedores")
    class ListarFornecedores {

        @Test
        @DisplayName("CT-FORNECEDORES-001: 200 com lista quando autenticado")
        void deveRetornar200ComListaQuandoAutenticado() throws Exception {
            mockMvc.perform(get("/fornecedores")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].numero").doesNotExist());
        }

        @Test
        @DisplayName("deve buscar por trecho do nome sem diferenciar maiusculas e minusculas")
        void deveBuscarPorNome() throws Exception {
            Long id = criarFornecedorRetornandoId("BuscaNomeFornecedor");

            mockMvc.perform(get("/fornecedores")
                    .param("nome", "nOmEfOr")
                    .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.hasItem(id.intValue())))
                .andExpect(jsonPath("$[*].nome")
                    .value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.containsStringIgnoringCase("nomefor"))));
        }

        @Test
        @DisplayName("busca encontra fornecedor por nome")
        void deveBuscarPorNomeComParametroUnificado() throws Exception {
            FornecedorRequestDTO request = buildRequestUnico("BuscaUnificadaNome");
            Long id = criarFornecedorRetornandoId(request);

            assertBuscaRetornaSomenteFornecedor("unificadanome", id);
        }

        @Test
        @DisplayName("busca encontra fornecedor por email")
        void deveBuscarPorEmailComParametroUnificado() throws Exception {
            FornecedorRequestDTO request = buildRequestUnico("FornecedorEmailNeutro");
            String termo = UUID.randomUUID().toString().substring(0, 8);
            request.setEmail("contato." + termo + "@fornecedor.com");
            Long id = criarFornecedorRetornandoId(request);

            assertBuscaRetornaSomenteFornecedor(termo.toUpperCase(), id);
        }

        @Test
        @DisplayName("busca encontra fornecedor por CNPJ")
        void deveBuscarPorCnpjComParametroUnificado() throws Exception {
            FornecedorRequestDTO request = buildRequestUnico("FornecedorCnpjNeutro");
            request.setCnpj("98765432000198");
            Long id = criarFornecedorRetornandoId(request);

            assertBuscaRetornaSomenteFornecedor("5432000198", id);
        }

        private void assertBuscaRetornaSomenteFornecedor(String busca, Long id) throws Exception {
            mockMvc.perform(get("/fornecedores")
                            .param("busca", busca)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(id));
        }

        @Test
        @DisplayName("deve listar todos quando nome estiver vazio")
        void deveListarTodosQuandoNomeVazio() throws Exception {
            Long id = criarFornecedorRetornandoId("FornecedorNomeVazio");

            mockMvc.perform(get("/fornecedores")
                    .param("nome", "")
                    .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.hasItem(id.intValue())));
        }

        @Test
        @DisplayName("CT-FORNECEDORES-003: 401 sem header de autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(get("/fornecedores"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-004: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/fornecedores")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token-fake-invalido"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // GET /fornecedores/{id} — autenticação + integração
    // ============================================================
    @Nested
    @DisplayName("GET /fornecedores/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("CT-FORNECEDORES-016: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(get("/fornecedores/{id}", 999999L))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-017: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/fornecedores/{id}", 999999L)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token-fake"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-015: 404 quando fornecedor não existe")
        void deveRetornar404QuandoNaoExiste() throws Exception {
            mockMvc.perform(get("/fornecedores/{id}", 999999L)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }
    }

    // ============================================================
    // POST /fornecedores — autenticação
    // ============================================================
    @Nested
    @DisplayName("POST /fornecedores")
    class CriarFornecedor {

        @Test
        @DisplayName("CT-FORNECEDORES-008: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(post("/fornecedores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // PUT /fornecedores/{id} — autenticação
    // ============================================================
    @Nested
    @DisplayName("PUT /fornecedores/{id}")
    class AtualizarFornecedor {

        @Test
        @DisplayName("CT-FORNECEDORES-022: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(put("/fornecedores/{id}", 999999L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // DELETE /fornecedores/{id} — autenticação
    // ============================================================
    @Nested
    @DisplayName("DELETE /fornecedores/{id}")
    class RemoverFornecedor {

        @Test
        @DisplayName("CT-FORNECEDORES-028: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(delete("/fornecedores/{id}", 999999L))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-029: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(delete("/fornecedores/{id}", 999999L)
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
        @DisplayName("CT-FORNECEDORES-032: fornecedor criado consta na listagem")
        void fornecedorCriadoConstaNaListagem() throws Exception {
            // Arrange + Act
            Long id = criarFornecedorRetornandoId("IntList");

            // Assert
            MvcResult listResult = mockMvc.perform(get("/fornecedores")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(listResult.getResponse().getContentAsString().contains("\"id\":" + id),
                    "Fornecedor recém-criado deveria aparecer na listagem");
        }

        @Test
        @DisplayName("CT-FORNECEDORES-033: fornecedor criado retornado em GET /{id}")
        void fornecedorCriadoRetornadoNaBuscaPorId() throws Exception {
            // Arrange
            Long id = criarFornecedorRetornandoId("BuscaPorId");

            // Act + Assert
            mockMvc.perform(get("/fornecedores/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id));
        }

        @Test
        @DisplayName("CT-FORNECEDORES-034: dados atualizados refletem na consulta por id")
        void atualizacaoRefleteNaConsulta() throws Exception {
            // Arrange
            Long id = criarFornecedorRetornandoId("AntesUpd");
            FornecedorRequestDTO update = buildRequestUnico("DepoisUpd");

            // Act
            mockMvc.perform(put("/fornecedores/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk());

            // Assert
            mockMvc.perform(get("/fornecedores/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value(update.getNome()))
                    .andExpect(jsonPath("$.email").value(update.getEmail()));
        }

        @Test
        @DisplayName("CT-FORNECEDORES-031/035: fornecedor removido retorna 404 ao consultar")
        void fornecedorRemovidoRetorna404NaConsulta() throws Exception {
            // Arrange
            Long id = criarFornecedorRetornandoId("RemBusca");

            // Act
            mockMvc.perform(delete("/fornecedores/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            // Assert
            mockMvc.perform(get("/fornecedores/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-036: fornecedor removido não consta mais na listagem")
        void fornecedorRemovidoNaoConstaNaListagem() throws Exception {
            // Arrange
            Long id = criarFornecedorRetornandoId("RemList");

            // Act
            mockMvc.perform(delete("/fornecedores/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            // Assert
            MvcResult listResult = mockMvc.perform(get("/fornecedores")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(!listResult.getResponse().getContentAsString().contains("\"id\":" + id + ","),
                    "Fornecedor removido não deveria mais constar na listagem");
        }
    }
}
