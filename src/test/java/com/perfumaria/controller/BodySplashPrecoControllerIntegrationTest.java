package com.perfumaria.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoRequestDTO;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Produto;
import com.perfumaria.model.TipoProduto;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.TipoProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("BodySplashPrecoController - Testes de Integração")
class BodySplashPrecoControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private TipoProdutoRepository tipoProdutoRepository;

    @Autowired
    private BodySplashPrecoRepository bodySplashPrecoRepository;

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

    @Test
    @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
    void funcionarioPodeConsultarMasNaoPodeCriarEditarOuExcluirPrecos() throws Exception {
        String body = objectMapper.writeValueAsString(buildRequest(1L));

        mockMvc.perform(get("/body-splash")).andExpect(status().isOk());
        mockMvc.perform(post("/body-splash").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/body-splash/1").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/body-splash/1")).andExpect(status().isForbidden());
    }

    @Test
    void rejeitaPrecoNegativoNaFronteiraHttp() throws Exception {
        BodySplashPrecoRequestDTO request = buildRequest(criarProdutoUnico());
        request.setPreco10ml(new BigDecimal("-0.01"));

        mockMvc.perform(post("/body-splash")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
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

    private Long criarProdutoUnico() {
        return criarProdutoUnico("Body Splash " + UUID.randomUUID().toString().substring(0, 8));
    }

    private Long criarProdutoUnico(String nome) {
        Categoria categoria = categoriaRepository.findByNomeIgnoreCase("Amadeirados").orElseThrow();
        Organizacao org = new Organizacao();
        org.setIdOrganizacao(1L);
        Produto p = new Produto();
        p.setNome(nome);
        p.setMarca("Marca Teste");
        p.setPrecoVenda(99.90);
        p.setPrecoPago(50.0);
        p.setDataCadastro(LocalDate.now());
        p.setStatus(1);
        p.setEstoqueAtual(0);
        p.setVolume(100.0);
        p.setMedida("ml");
        p.setCategoria(categoria);
        p.setTipoProduto(tipoProdutoRepository.findByCodigoIgnoreCase("BODY_SPLASH").orElseThrow());
        p.setOrganizacao(org);
        return produtoRepository.save(p).getIdProduto();
    }

    private BodySplashPrecoRequestDTO buildRequest(Long produtoId) {
        BodySplashPrecoRequestDTO dto = new BodySplashPrecoRequestDTO();
        dto.setProdutoId(produtoId);
        dto.setPreco10ml(new BigDecimal("20.00"));
        dto.setPreco15ml(new BigDecimal("30.00"));
        dto.setPreco20ml(new BigDecimal("40.00"));
        dto.setPreco25ml(new BigDecimal("50.00"));
        dto.setPreco30ml(new BigDecimal("60.00"));
        return dto;
    }

    private long criarBodySplashRetornandoId(Long produtoId) throws Exception {
        BodySplashPrecoRequestDTO req = buildRequest(produtoId);
        MvcResult result = mockMvc.perform(post("/body-splash")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    // ============================================================
    // GET /body-splash
    // ============================================================
    @Nested
    @DisplayName("GET /body-splash")
    class Listar {

        @Test
        @DisplayName("CT-BODYSPLASH-001: deve retornar 200 e lista")
        void deveRetornar200() throws Exception {
            mockMvc.perform(get("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.number").value(0))
                    .andExpect(jsonPath("$.size").value(20));
        }

                @Test
                @DisplayName("deve filtrar página por produto.nome usando busca sem diferenciar maiúsculas e minúsculas")
                void deveFiltrarPorNomeDoProdutoComBuscaIgnoreCase() throws Exception {
                    String termoUnico = UUID.randomUUID().toString().substring(0, 8);
                    Long produtoEncontradoId = criarProdutoUnico("Brisa " + termoUnico.toUpperCase());
                    Long outroProdutoId = criarProdutoUnico("Brisa sem correspondencia");
                    criarBodySplashRetornandoId(produtoEncontradoId);
                    criarBodySplashRetornandoId(outroProdutoId);

                    mockMvc.perform(get("/body-splash")
                            .param("page", "0")
                            .param("size", "10")
                            .param("busca", termoUnico.toLowerCase())
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.number").value(0))
                        .andExpect(jsonPath("$.size").value(10))
                        .andExpect(jsonPath("$.totalElements").value(1))
                        .andExpect(jsonPath("$.content[0].produtoNome")
                            .value(org.hamcrest.Matchers.containsStringIgnoringCase(termoUnico)));
                }

        @Test
        @DisplayName("CT-BODYSPLASH-002: deve retornar 401 sem token")
        void deveRetornar401SemToken() throws Exception {
            mockMvc.perform(get("/body-splash"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-003: deve retornar 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-004: resposta segue contrato BodySplashPrecoResponseDTO")
        void deveValidarContrato() throws Exception {
            Long produtoId = criarProdutoUnico();
            criarBodySplashRetornandoId(produtoId);

                mockMvc.perform(get("/body-splash").param("produtoId", produtoId.toString())
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").exists())
                    .andExpect(jsonPath("$.content[0].produtoId").doesNotExist())
                    .andExpect(jsonPath("$.content[0].produtoNome").isString())
                    .andExpect(jsonPath("$.content[0].preco10ml").exists())
                    .andExpect(jsonPath("$.content[0].preco15ml").exists())
                    .andExpect(jsonPath("$.content[0].preco20ml").exists())
                    .andExpect(jsonPath("$.content[0].preco25ml").exists())
                    .andExpect(jsonPath("$.content[0].preco30ml").exists())
                    .andExpect(jsonPath("$.content[0].campoInexistente").doesNotExist());
            }

            @Test
            @DisplayName("CT-BODYSPLASH-004A: deve rejeitar paginação inválida")
            void deveRejeitarPaginacaoInvalida() throws Exception {
                mockMvc.perform(get("/body-splash").param("page", "-1")
                        .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());

                mockMvc.perform(get("/body-splash").param("size", "101")
                        .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }
    }

    // ============================================================
    // GET /body-splash/{id}
    // ============================================================
    @Nested
    @DisplayName("GET /body-splash/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("CT-BODYSPLASH-005: deve retornar 200 e registro por ID válido")
        void deveRetornarPorId() throws Exception {
            Long produtoId = criarProdutoUnico();
            long id = criarBodySplashRetornandoId(produtoId);

            mockMvc.perform(get("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.produtoId").doesNotExist())
                    .andExpect(jsonPath("$.produtoNome").isString());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-006: deve retornar 404 para ID inexistente")
        void deveRetornar404() throws Exception {
            mockMvc.perform(get("/body-splash/999999")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-007: deve retornar 401 sem token")
        void deveRetornar401() throws Exception {
            mockMvc.perform(get("/body-splash/1"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-008: deve retornar 400 com ID inválido")
        void deveRetornar400IdInvalido() throws Exception {
            mockMvc.perform(get("/body-splash/abc")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }
    }

    // ============================================================
    // GET /body-splash?produtoId={produtoId}
    // ============================================================
    @Nested
    @DisplayName("GET /body-splash?produtoId={produtoId}")
    class BuscarPorProduto {

        @Test
        @DisplayName("CT-BODYSPLASH-009: deve retornar 200 quando produto possui body splash")
        void deveRetornarPorProduto() throws Exception {
            Long produtoId = criarProdutoUnico();
            criarBodySplashRetornandoId(produtoId);

                mockMvc.perform(get("/body-splash").param("produtoId", produtoId.toString())
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.content[0].produtoNome").isString());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-010: deve retornar página vazia quando produto não possui body splash")
        void deveRetornarPaginaVazia() throws Exception {
            mockMvc.perform(get("/body-splash").param("produtoId", "999999")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-011: deve retornar 401 sem token")
        void deveRetornar401() throws Exception {
                mockMvc.perform(get("/body-splash").param("produtoId", "1"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ============================================================
    // POST /body-splash
    // ============================================================
    @Nested
    @DisplayName("POST /body-splash")
    class Criar {

        @Test
        @DisplayName("CT-BODYSPLASH-012: deve criar com dados válidos e retornar 201")
        void deveCriar() throws Exception {
            Long produtoId = criarProdutoUnico();
            BodySplashPrecoRequestDTO req = buildRequest(produtoId);

            mockMvc.perform(post("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.produtoId").doesNotExist())
                    .andExpect(jsonPath("$.produtoNome").isString());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-013: deve retornar 401 sem token")
        void deveRetornar401SemToken() throws Exception {
            BodySplashPrecoRequestDTO req = buildRequest(1L);

            mockMvc.perform(post("/body-splash")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-014: deve retornar 400 com corpo vazio")
        void deveRetornar400CorpoVazio() throws Exception {
            mockMvc.perform(post("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-015: deve retornar 400 sem campos obrigatórios")
        void deveRetornar400SemCamposObrigatorios() throws Exception {
            mockMvc.perform(post("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-016: deve retornar 400 com JSON malformado")
        void deveRetornar400JsonMalformado() throws Exception {
            mockMvc.perform(post("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{produtoId invalido"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-017: deve retornar 404 com produto inexistente")
        void deveRetornar404ProdutoInexistente() throws Exception {
            BodySplashPrecoRequestDTO req = buildRequest(999999L);

            mockMvc.perform(post("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-018: deve retornar 409 quando produto já possui body splash")
        void deveRetornar409Duplicado() throws Exception {
            Long produtoId = criarProdutoUnico();
            criarBodySplashRetornandoId(produtoId);
            BodySplashPrecoRequestDTO req = buildRequest(produtoId);

            mockMvc.perform(post("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-019: resposta de criação segue contrato")
        void deveValidarContrato() throws Exception {
            Long produtoId = criarProdutoUnico();
            BodySplashPrecoRequestDTO req = buildRequest(produtoId);

            mockMvc.perform(post("/body-splash")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.produtoId").doesNotExist())
                    .andExpect(jsonPath("$.produtoNome").isString())
                    .andExpect(jsonPath("$.preco10ml").exists())
                    .andExpect(jsonPath("$.preco30ml").exists());
        }
    }

    // ============================================================
    // PUT /body-splash/{id}
    // ============================================================
    @Nested
    @DisplayName("PUT /body-splash/{id}")
    class Atualizar {

        @Test
        @DisplayName("CT-BODYSPLASH-020: deve atualizar com dados válidos")
        void deveAtualizar() throws Exception {
            Long produtoId = criarProdutoUnico();
            long id = criarBodySplashRetornandoId(produtoId);
            BodySplashPrecoRequestDTO req = buildRequest(produtoId);
            req.setPreco10ml(new BigDecimal("99.99"));

            mockMvc.perform(put("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.preco10ml").value(99.99));
        }

        @Test
        @DisplayName("CT-BODYSPLASH-021: deve retornar 404 para registro inexistente")
        void deveRetornar404() throws Exception {
            Long produtoId = criarProdutoUnico();
            BodySplashPrecoRequestDTO req = buildRequest(produtoId);

            mockMvc.perform(put("/body-splash/999999")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-022: deve retornar 401 sem token")
        void deveRetornar401() throws Exception {
            BodySplashPrecoRequestDTO req = buildRequest(1L);

            mockMvc.perform(put("/body-splash/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-023: deve retornar 400 com corpo vazio")
        void deveRetornar400CorpoVazio() throws Exception {
            Long produtoId = criarProdutoUnico();
            long id = criarBodySplashRetornandoId(produtoId);

            mockMvc.perform(put("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-024: deve retornar 400 sem campos obrigatórios")
        void deveRetornar400SemCamposObrigatorios() throws Exception {
            Long produtoId = criarProdutoUnico();
            long id = criarBodySplashRetornandoId(produtoId);

            mockMvc.perform(put("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-025: deve retornar 400 com ID inválido")
        void deveRetornar400IdInvalido() throws Exception {
            BodySplashPrecoRequestDTO req = buildRequest(1L);

            mockMvc.perform(put("/body-splash/abc")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-026: deve retornar 409 quando outro registro usa o produto")
        void deveRetornar409Duplicado() throws Exception {
            Long produtoA = criarProdutoUnico();
            Long produtoB = criarProdutoUnico();
            long idA = criarBodySplashRetornandoId(produtoA);
            criarBodySplashRetornandoId(produtoB);

            BodySplashPrecoRequestDTO req = buildRequest(produtoB);

            mockMvc.perform(put("/body-splash/" + idA)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-027: resposta de atualização segue contrato")
        void deveValidarContrato() throws Exception {
            Long produtoId = criarProdutoUnico();
            long id = criarBodySplashRetornandoId(produtoId);
            BodySplashPrecoRequestDTO req = buildRequest(produtoId);

            mockMvc.perform(put("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.produtoId").doesNotExist())
                    .andExpect(jsonPath("$.produtoNome").isString())
                    .andExpect(jsonPath("$.preco10ml").exists())
                    .andExpect(jsonPath("$.campoInexistente").doesNotExist());
        }
    }

    // ============================================================
    // DELETE /body-splash/{id}
    // ============================================================
    @Nested
    @DisplayName("DELETE /body-splash/{id}")
    class Remover {

        @Test
        @DisplayName("CT-BODYSPLASH-028: deve remover e retornar 204")
        void deveRemover() throws Exception {
            Long produtoId = criarProdutoUnico();
            long id = criarBodySplashRetornandoId(produtoId);

            mockMvc.perform(delete("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-029: deve retornar 404 para ID inexistente")
        void deveRetornar404() throws Exception {
            mockMvc.perform(delete("/body-splash/999999")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-030: deve retornar 401 sem token")
        void deveRetornar401() throws Exception {
            mockMvc.perform(delete("/body-splash/1"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-BODYSPLASH-031: deve retornar 400 com ID inválido")
        void deveRetornar400IdInvalido() throws Exception {
            mockMvc.perform(delete("/body-splash/abc")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }
    }

    // ============================================================
    // Integração entre operações
    // ============================================================
    @Nested
    @DisplayName("Integração entre operações")
    class Integracao {

        @Test
        @DisplayName("CT-BODYSPLASH-032: criar → buscar → atualizar → remover")
        void cicloCompleto() throws Exception {
            Long produtoId = criarProdutoUnico();

            // criar
            long id = criarBodySplashRetornandoId(produtoId);

            // buscar
            mockMvc.perform(get("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk());

            // atualizar
            BodySplashPrecoRequestDTO req = buildRequest(produtoId);
            req.setPreco30ml(new BigDecimal("88.88"));
            mockMvc.perform(put("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.preco30ml").value(88.88));

            // remover
            mockMvc.perform(delete("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            // confirmar remoção
            mockMvc.perform(get("/body-splash/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }
    }
}
