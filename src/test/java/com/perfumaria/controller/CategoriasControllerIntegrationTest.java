package com.perfumaria.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.categoria.CategoriaRequestDTO;
import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.model.Genero;
import com.perfumaria.model.Medida;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("CategoriasController - Testes de Integração")
class CategoriasControllerIntegrationTest {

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

    private String nomeUnico() {
        return "Cat-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private CategoriaRequestDTO buildRequest(String nome) {
        CategoriaRequestDTO dto = new CategoriaRequestDTO();
        dto.setNome(nome);
        return dto;
    }

    private long criarCategoriaRetornandoId(String nome) throws Exception {
        CategoriaRequestDTO req = buildRequest(nome);
        MvcResult result = mockMvc.perform(post("/categorias")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    private long criarProdutoRetornandoId(Long categoriaId) throws Exception {
        ProdutoRequestDTO request = new ProdutoRequestDTO();
        request.setNome("Produto-" + UUID.randomUUID().toString().substring(0, 8));
        request.setMarca("Marca Teste");
        request.setPrecoVenda(100.0);
        request.setPrecoCompra(50.0);
        request.setVolume(100.0);
        request.setGenero(Genero.UNISSEX);
        request.setMedida(Medida.ML);
        request.setEstoqueAtual(5);
        request.setFkCategoria(categoriaId);

        MvcResult result = mockMvc.perform(post("/produtos")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    // ============================================================
    // GET /categorias
    // ============================================================
    @Nested
    @DisplayName("GET /categorias")
    class ListarCategorias {

        @Test
        @DisplayName("CT-CATEGORIAS-001: deve retornar 200 e lista de categorias com contrato")
        void deveRetornarListaComAutenticacao() throws Exception {
            mockMvc.perform(get("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[0].id").isNumber())
                    .andExpect(jsonPath("$[0].nome").isString())
                    .andExpect(jsonPath("$[0].qtdProdVinculados").isNumber());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-003: deve retornar 401 sem autenticação")
        void deveRetornar401SemToken() throws Exception {
            mockMvc.perform(get("/categorias"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-004: deve retornar 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido.aqui"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-005: deve retornar 401 com token expirado")
        void deveRetornar401ComTokenExpirado() throws Exception {
            mockMvc.perform(get("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBwZXJmdW1hcmlhLmNvbSIsImlhdCI6MTYwMDAwMDAwMCwiZXhwIjoxNjAwMDAwMDAxfQ.invalidsig"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-006: resposta segue contrato CategoriaResponseDTO")
        void deveValidarContrato() throws Exception {
            mockMvc.perform(get("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").exists())
                    .andExpect(jsonPath("$[0].nome").exists())
                    .andExpect(jsonPath("$[0].qtdProdVinculados").exists())
                    .andExpect(jsonPath("$[0].campoInexistente").doesNotExist());
        }
    }

    // ============================================================
    // POST /categorias
    // ============================================================
    @Nested
    @DisplayName("POST /categorias")
    class CriarCategoria {

        @Test
        @DisplayName("perfil de funcionário não pode criar categoria")
        void funcionarioNaoPodeCriarCategoria() throws Exception {
            mockMvc.perform(post("/categorias")
                            .with(user("funcionario").roles("FUNCIONARIO"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(buildRequest(nomeUnico()))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-007: deve criar categoria com dados válidos e retornar 201")
        void deveCriarCategoriaValida() throws Exception {
            String nome = nomeUnico();
            CategoriaRequestDTO req = buildRequest(nome);

            mockMvc.perform(post("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.nome").value(nome))
                    .andExpect(jsonPath("$.qtdProdVinculados").value(0));
        }

        @Test
        @DisplayName("CT-CATEGORIAS-008: deve retornar 401 sem autenticação")
        void deveRetornar401SemToken() throws Exception {
            CategoriaRequestDTO req = buildRequest(nomeUnico());

            mockMvc.perform(post("/categorias")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-009: deve retornar 400 com corpo vazio")
        void deveRetornar400ComCorpoVazio() throws Exception {
            mockMvc.perform(post("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-010: deve retornar 400 com campos obrigatórios ausentes")
        void deveRetornar400SemCamposObrigatorios() throws Exception {
            mockMvc.perform(post("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-011: deve retornar 400 com tipo de dado inválido")
        void deveRetornar400ComTipoDadoInvalido() throws Exception {
            mockMvc.perform(post("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\": [\"array\"]}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-012: deve retornar 400 com JSON malformado")
        void deveRetornar400ComJsonMalformado() throws Exception {
            mockMvc.perform(post("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{nome: invalido"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-013: resposta de criação segue contrato CategoriaResponseDTO")
        void deveValidarContratoCriacao() throws Exception {
            CategoriaRequestDTO req = buildRequest(nomeUnico());

            mockMvc.perform(post("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.nome").isString())
                    .andExpect(jsonPath("$.qtdProdVinculados").isNumber());
        }
    }

    // ============================================================
    // GET /categorias/{id}
    // ============================================================
    @Nested
    @DisplayName("GET /categorias/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("CT-CATEGORIAS-014: deve retornar 200 e categoria por ID válido")
        void deveRetornarCategoriaPorId() throws Exception {
            String nome = nomeUnico();
            long id = criarCategoriaRetornandoId(nome);

            mockMvc.perform(get("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nome").value(nome));
        }

        @Test
        @DisplayName("CT-CATEGORIAS-015: deve retornar 404 para ID inexistente")
        void deveRetornar404ParaIdInexistente() throws Exception {
            mockMvc.perform(get("/categorias/999999")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-016: deve retornar 401 sem autenticação")
        void deveRetornar401SemToken() throws Exception {
            mockMvc.perform(get("/categorias/1"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-017: deve retornar 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/categorias/1")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-018: deve retornar 400 para ID em formato inválido")
        void deveRetornar400ParaIdInvalido() throws Exception {
            mockMvc.perform(get("/categorias/id-invalido")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-019: resposta segue contrato CategoriaResponseDTO")
        void deveValidarContrato() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());

            mockMvc.perform(get("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.nome").isString())
                    .andExpect(jsonPath("$.qtdProdVinculados").isNumber())
                    .andExpect(jsonPath("$.campoInexistente").doesNotExist());
        }
    }

    // ============================================================
    // PUT /categorias/{id}
    // ============================================================
    @Nested
    @DisplayName("PUT /categorias/{id}")
    class AtualizarCategoria {

        @Test
        @DisplayName("CT-CATEGORIAS-020: deve atualizar categoria com dados válidos")
        void deveAtualizarCategoria() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());
            String novoNome = nomeUnico();
            CategoriaRequestDTO req = buildRequest(novoNome);

            mockMvc.perform(put("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nome").value(novoNome));
        }

        @Test
        @DisplayName("CT-CATEGORIAS-021: deve retornar 404 para categoria inexistente")
        void deveRetornar404ParaCategoriaInexistente() throws Exception {
            CategoriaRequestDTO req = buildRequest(nomeUnico());

            mockMvc.perform(put("/categorias/999999")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-022: deve retornar 401 sem autenticação")
        void deveRetornar401SemToken() throws Exception {
            CategoriaRequestDTO req = buildRequest(nomeUnico());

            mockMvc.perform(put("/categorias/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-023: deve retornar 400 com corpo vazio")
        void deveRetornar400ComCorpoVazio() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());

            mockMvc.perform(put("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-024: deve retornar 400 com campos obrigatórios ausentes")
        void deveRetornar400SemCamposObrigatorios() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());

            mockMvc.perform(put("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-025: deve retornar 400 para ID em formato inválido")
        void deveRetornar400ParaIdInvalido() throws Exception {
            CategoriaRequestDTO req = buildRequest(nomeUnico());

            mockMvc.perform(put("/categorias/id-invalido")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-026: deve retornar 400 com payload malformado")
        void deveRetornar400ComJsonMalformado() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());

            mockMvc.perform(put("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{nome invalido"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-027: resposta de atualização segue contrato CategoriaResponseDTO")
        void deveValidarContrato() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());
            String novoNome = nomeUnico();
            CategoriaRequestDTO req = buildRequest(novoNome);

            mockMvc.perform(put("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.nome").isString())
                    .andExpect(jsonPath("$.qtdProdVinculados").isNumber())
                    .andExpect(jsonPath("$.campoInexistente").doesNotExist());
        }
    }

    // ============================================================
    // DELETE /categorias/{id}
    // ============================================================
    @Nested
    @DisplayName("DELETE /categorias/{id}")
    class RemoverCategoria {

        @Test
        @DisplayName("CT-CATEGORIAS-028: deve remover categoria e retornar 204")
        void deveRemoverCategoria() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());

            mockMvc.perform(delete("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-029: deve retornar 404 para ID inexistente")
        void deveRetornar404ParaIdInexistente() throws Exception {
            mockMvc.perform(delete("/categorias/999999")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-030: deve retornar 401 sem autenticação")
        void deveRetornar401SemToken() throws Exception {
            mockMvc.perform(delete("/categorias/1"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-031: deve retornar 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(delete("/categorias/1")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-032: deve retornar 400 para ID em formato inválido")
        void deveRetornar400ParaIdInvalido() throws Exception {
            mockMvc.perform(delete("/categorias/id-invalido")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-033: categoria removida não é mais acessível")
        void deveValidarQueRemovidaNaoExisteMais() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());

            mockMvc.perform(delete("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            mockMvc.perform(get("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

                @Test
                @DisplayName("deve transferir produtos para não vinculado e excluir a categoria")
                void deveTransferirProdutosAntesDeExcluirCategoria() throws Exception {
                    long categoriaId = criarCategoriaRetornandoId(nomeUnico());
                    long produtoId = criarProdutoRetornandoId(categoriaId);

                    mockMvc.perform(delete("/categorias/" + categoriaId)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                        .andExpect(status().isNoContent());

                    mockMvc.perform(get("/categorias/" + categoriaId)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                        .andExpect(status().isNotFound());

                    mockMvc.perform(get("/produtos/id/" + produtoId)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.fkCategoria").value(org.hamcrest.Matchers.not(categoriaId)))
                        .andExpect(jsonPath("$.categoriaNome").value("Não vinculado"));
                }

                    @Test
                    @Transactional
                    @DisplayName("deve excluir a categoria seed 1 sem violar a FK de produtos")
                    void deveExcluirCategoriaSeedComProdutosVinculados() throws Exception {
                        mockMvc.perform(delete("/categorias/1")
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                            .andExpect(status().isNoContent());

                        mockMvc.perform(get("/categorias/1")
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                            .andExpect(status().isNotFound());

                        mockMvc.perform(get("/produtos/busca")
                                .param("nome", "Sauvage")
                                .header(HttpHeaders.AUTHORIZATION, bearer()))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$[0].categoriaNome").value("Não vinculado"));
                    }
    }

    // ============================================================
    // Testes de Integração entre operações
    // ============================================================
    @Nested
    @DisplayName("Integração entre operações")
    class IntegracaoOperacoes {

        @Test
        @DisplayName("CT-CATEGORIAS-034: categoria criada consta na listagem")
        void deveMostrarCategoriaCriadaNaListagem() throws Exception {
            String nome = nomeUnico();
            criarCategoriaRetornandoId(nome);

            MvcResult result = mockMvc.perform(get("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andReturn();

            String responseBody = result.getResponse().getContentAsString();
            assertTrue(responseBody.contains(nome));
        }

        @Test
        @DisplayName("CT-CATEGORIAS-035: categoria criada retornada na busca por ID")
        void deveRetornarCategoriaCriadaPorId() throws Exception {
            String nome = nomeUnico();
            long id = criarCategoriaRetornandoId(nome);

            mockMvc.perform(get("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nome").value(nome));
        }

        @Test
        @DisplayName("CT-CATEGORIAS-036: dados atualizados refletidos na consulta por ID")
        void deveRefletirAtualizacaoNaConsulta() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());
            String novoNome = nomeUnico();
            CategoriaRequestDTO req = buildRequest(novoNome);

            mockMvc.perform(put("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value(novoNome));
        }

        @Test
        @DisplayName("CT-CATEGORIAS-037: recurso removido retorna 404 na busca")
        void deveRetornar404AposRemocao() throws Exception {
            long id = criarCategoriaRetornandoId(nomeUnico());

            mockMvc.perform(delete("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            mockMvc.perform(get("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-CATEGORIAS-038: categoria excluída não aparece na listagem")
        void deveNaoAparecerNaListagemAposRemocao() throws Exception {
            String nome = nomeUnico();
            long id = criarCategoriaRetornandoId(nome);

            mockMvc.perform(delete("/categorias/" + id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            MvcResult result = mockMvc.perform(get("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andReturn();

            String responseBody = result.getResponse().getContentAsString();
            assertTrue(!responseBody.contains("\"id\":" + id));
        }
    }

    // ============================================================
    // CT-CATEGORIAS-002: lista vazia (cenário específico)
    // ============================================================
    @Nested
    @DisplayName("Cenários complementares")
    class Complementares {

        @Test
        @DisplayName("CT-CATEGORIAS-002: retorna 200 com formato JSON mesmo com dados (valida formato)")
        void deveRetornarFormatoJsonValido() throws Exception {
            mockMvc.perform(get("/categorias")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }
    }
}
