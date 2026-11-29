package com.perfumaria.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.model.Genero;
import com.perfumaria.model.Medida;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Organizacao;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.OrganizacaoRepository;
import com.perfumaria.repository.ProdutoRepository;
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
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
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
@DisplayName("ProdutosController - Testes de Integração (TDD)")
class ProdutosControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private OrganizacaoRepository organizacaoRepository;
    @Autowired
    private ProdutoRepository produtoRepository;

    private MockMvc mockMvc;
    private String tokenValido;

    private static final String EMAIL_ADMIN = "admin@perfumaria.com";
    private static final String SENHA_ADMIN = "admin123";

    private static final long CATEGORIA_PERFUME = 1L;
    private static final long CATEGORIA_DECANT = 2L;
    private static final long CATEGORIA_CREME = 3L;
    private static final long CATEGORIA_INEXISTENTE = 999_999L;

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

    private ProdutoRequestDTO buildRequestUnico(String prefixoNome, Long fkCategoria) {
        ProdutoRequestDTO req = new ProdutoRequestDTO();
        req.setNome(prefixoNome + "-" + UUID.randomUUID().toString().substring(0, 6));
        req.setMarca("MarcaTeste");
        req.setPrecoVenda(199.90);
        req.setPrecoCompra(99.90);
        req.setVolume(100.0);
        req.setGenero(Genero.UNISSEX);
        req.setMedida(Medida.ML);
        req.setEstoqueAtual(15);
        req.setFkCategoria(fkCategoria);
        return req;
    }

    private long criarProdutoRetornandoId(String prefixoNome, Long fkCategoria) throws Exception {
        return criarProdutoRetornandoBody(prefixoNome, fkCategoria).get("id").asLong();
    }

    private JsonNode criarProdutoRetornandoBody(String prefixoNome, Long fkCategoria) throws Exception {
        ProdutoRequestDTO req = buildRequestUnico(prefixoNome, fkCategoria);
        MvcResult result = mockMvc.perform(post("/produtos")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        ObjectNode body = (ObjectNode) objectMapper.readTree(result.getResponse().getContentAsString());
        body.put("__nomeEnviado", req.getNome());
        return body;
    }

    private Categoria novaCategoria(String nome) {
        Categoria categoria = new Categoria();
        categoria.setNome(nome + "-" + UUID.randomUUID().toString().substring(0, 6));
        return categoria;
    }

    private long criarProdutoTipo(Long categoriaId, String tipo) throws Exception {
        ProdutoRequestDTO request = buildRequestUnico("Filtro", categoriaId);
        request.setTipoProduto(tipo);
        request.setEstoqueAtual(0);
        MvcResult resultado = mockMvc.perform(post("/produtos").header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(resultado.getResponse().getContentAsString()).get("id").asLong();
    }

    @Nested
    @DisplayName("GET /produtos")
    class ListarProdutos {

                @Test
                @Transactional
                void deveListarCategoriasPorTipoOrganizacaoEStatusSemPaginacao() throws Exception {
                        Categoria perfume = categoriaRepository.save(novaCategoria("Perfume filtro"));
                        Categoria splash = categoriaRepository.save(novaCategoria("Splash filtro"));
                        Categoria inativa = categoriaRepository.save(novaCategoria("Inativa filtro"));
                        Categoria outraOrg = categoriaRepository.save(novaCategoria("Outra org filtro"));
                        Categoria vazia = categoriaRepository.save(novaCategoria("Vazia filtro"));
                        criarProdutoTipo(perfume.getIdCategoria(), "PERFUME");
                        criarProdutoTipo(perfume.getIdCategoria(), "PERFUME");
                        criarProdutoTipo(splash.getIdCategoria(), "BODY_SPLASH");
                        long produtoInativo = criarProdutoTipo(inativa.getIdCategoria(), "PERFUME");
                        mockMvc.perform(delete("/produtos/" + produtoInativo).header(HttpHeaders.AUTHORIZATION, bearer()))
                                .andExpect(status().isNoContent());
                        long produtoOutraOrg = criarProdutoTipo(outraOrg.getIdCategoria(), "PERFUME");
                        Organizacao org = new Organizacao();
                        org.setNome("Outra org " + UUID.randomUUID().toString().substring(0, 8));
                        org = organizacaoRepository.save(org);
                        var produto = produtoRepository.findById(produtoOutraOrg).orElseThrow();
                        produto.setOrganizacao(org);
                        produtoRepository.saveAndFlush(produto);

                        MvcResult resposta = mockMvc.perform(get("/produtos/filtros/categorias")
                                        .header(HttpHeaders.AUTHORIZATION, bearer()).param("tipoProduto", "PERFUME"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasItem(perfume.getIdCategoria().intValue())))
                                .andExpect(jsonPath("$", not(hasItem(splash.getIdCategoria().intValue()))))
                                .andExpect(jsonPath("$", not(hasItem(inativa.getIdCategoria().intValue()))))
                                .andExpect(jsonPath("$", not(hasItem(outraOrg.getIdCategoria().intValue()))))
                                .andExpect(jsonPath("$", not(hasItem(vazia.getIdCategoria().intValue()))))
                                .andReturn();
                        JsonNode ids = objectMapper.readTree(resposta.getResponse().getContentAsString());
                        int encontrados = 0;
                        for (JsonNode id : ids) if (id.asLong() == perfume.getIdCategoria()) encontrados++;
                        assertEquals(1, encontrados);

                        mockMvc.perform(get("/produtos/filtros/categorias")
                                        .header(HttpHeaders.AUTHORIZATION, bearer()).param("tipoProduto", "BODY_SPLASH"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasItem(splash.getIdCategoria().intValue())))
                                .andExpect(jsonPath("$", not(hasItem(perfume.getIdCategoria().intValue()))));
                        mockMvc.perform(get("/produtos/filtros/categorias")
                                        .header(HttpHeaders.AUTHORIZATION, bearer()).param("tipoProduto", " "))
                                .andExpect(status().isBadRequest());
                        mockMvc.perform(get("/produtos/filtros/categorias").param("tipoProduto", "PERFUME"))
                                .andExpect(status().isUnauthorized());
                }

                @Test
                @Transactional
                void deveFiltrarProdutosPorTipoSemDependerDaCategoria() throws Exception {
                        String prefixo = "FiltroTipo-" + UUID.randomUUID().toString().substring(0, 8);
                        ProdutoRequestDTO perfume = buildRequestUnico(prefixo + "-Perfume", CATEGORIA_PERFUME);
                        perfume.setTipoProduto("PERFUME");
                        ProdutoRequestDTO bodySplash = buildRequestUnico(prefixo + "-Splash", CATEGORIA_PERFUME);
                        bodySplash.setTipoProduto("BODY_SPLASH");
                        for (ProdutoRequestDTO produto : new ProdutoRequestDTO[]{perfume, bodySplash}) {
                                mockMvc.perform(post("/produtos").header(HttpHeaders.AUTHORIZATION, bearer())
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(produto)))
                                        .andExpect(status().isCreated());
                        }

                        mockMvc.perform(get("/produtos").header(HttpHeaders.AUTHORIZATION, bearer())
                                        .param("nome", prefixo)
                                        .param("tipoProduto", "BODY_SPLASH")
                                        .param("page", "0").param("size", "10"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.totalElements").value(1))
                                .andExpect(jsonPath("$.content[0].tipoProduto").value("BODY_SPLASH"))
                                .andExpect(jsonPath("$.content[0].nome").value(bodySplash.getNome()));
                }

                @Test
                @Transactional
                void devePaginar23ProdutosEOrdenarTodasAsColunas() throws Exception {
                            String prefixo = "Paginacao-" + UUID.randomUUID().toString().substring(0, 8);
                        for (int indice = 0; indice < 23; indice++) {
                                ProdutoRequestDTO request = buildRequestUnico(prefixo, indice % 2 == 0 ? CATEGORIA_PERFUME : CATEGORIA_CREME);
                                request.setPrecoVenda(100.0 + indice);
                                request.setPrecoCompra(indice == 0 ? 0.0 : 80.0 - indice);
                                request.setVolume(indice == 0 ? null : 30.0 + indice);
                                request.setEstoqueAtual(indice);
                                mockMvc.perform(post("/produtos").header(HttpHeaders.AUTHORIZATION, bearer())
                                                                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                                                .andExpect(status().isCreated());
                        }

                        for (String campo : new String[]{"nome", "marca", "categoriaNome", "volume", "estoqueAtual", "precoVenda", "precoCompra", "margem"}) {
                                for (String direcao : new String[]{"asc", "desc"}) {
                                        Set<Long> ids = new HashSet<>();
                                        JsonNode anterior = null;
                                        for (int pagina = 0; pagina < 3; pagina++) {
                                                MvcResult resposta = mockMvc.perform(get("/produtos").header(HttpHeaders.AUTHORIZATION, bearer())
                                                                                .param("nome", prefixo).param("page", String.valueOf(pagina)).param("size", "10")
                                                                                .param("ordenacao", campo + "," + direcao))
                                                                .andExpect(status().isOk())
                                                                .andExpect(jsonPath("$.totalElements").value(23))
                                                                .andExpect(jsonPath("$.totalPages").value(3))
                                                                .andExpect(jsonPath("$.content.length()").value(pagina == 2 ? 3 : 10))
                                                                .andReturn();
                                                for (JsonNode produto : objectMapper.readTree(resposta.getResponse().getContentAsString()).get("content")) {
                                                        assertTrue(ids.add(produto.get("id").asLong()), "Produto repetido entre paginas");
                                                        JsonNode valor = produto.get(campo);
                                                        if (valor != null && !valor.isNull()) {
                                                                if (anterior != null) {
                                                                        int comparacao = valor.isNumber() ? Double.compare(anterior.asDouble(), valor.asDouble())
                                                                                        : anterior.asText().compareTo(valor.asText());
                                                                        assertTrue(direcao.equals("asc") ? comparacao <= 0 : comparacao >= 0, campo + "," + direcao);
                                                                }
                                                                anterior = valor;
                                                        }
                                                }
                                        }
                                        assertEquals(23, ids.size());
                                }
                        }
                }

                @Test
                void deveFiltrarEstoqueAntesDePaginar() throws Exception {
                        mockMvc.perform(get("/produtos").header(HttpHeaders.AUTHORIZATION, bearer())
                                                        .param("nome", "Sauvage").param("categoriaId", String.valueOf(CATEGORIA_PERFUME))
                                                        .param("estoqueMax", "6").param("size", "10"))
                                        .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
                        mockMvc.perform(get("/produtos").header(HttpHeaders.AUTHORIZATION, bearer())
                                                        .param("nome", "Sauvage").param("categoriaId", String.valueOf(CATEGORIA_PERFUME))
                                                        .param("estoqueMin", "7").param("size", "10"))
                                        .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
                        mockMvc.perform(get("/produtos").header(HttpHeaders.AUTHORIZATION, bearer())
                                                        .param("estoqueMin", "7").param("estoqueMax", "6"))
                                        .andExpect(status().isBadRequest());
                }

        @Test
        @DisplayName("CT-PRODUTOS-001/006: 200 + lista de produtos seguindo contrato")
        void deveRetornar200ComListaDeProdutos() throws Exception {
            mockMvc.perform(get("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)))
                    .andExpect(jsonPath("$.number").value(0))
                    .andExpect(jsonPath("$.size").value(20))
                    .andExpect(jsonPath("$.content[0].id").exists())
                    .andExpect(jsonPath("$.content[0].nome").exists())
                    .andExpect(jsonPath("$.content[0].marca").exists())
                    .andExpect(jsonPath("$.content[0].precoVenda").exists())
                    .andExpect(jsonPath("$.content[0].estoqueAtual").exists())
                    .andExpect(jsonPath("$.content[0].fkCategoria").exists())
                    .andExpect(jsonPath("$.content[0].categoriaNome").exists())
                    .andExpect(jsonPath("$.content[0].fkOrganizacao").exists())
                    .andExpect(jsonPath("$.content[0].organizacaoNome").exists());
        }

        @Test
        @DisplayName("retorna página filtrada e ordenada somente por campo permitido")
        void deveAplicarFiltrosCombinados() throws Exception {
            mockMvc.perform(get("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .param("status", "1")
                            .param("marca", "Dior")
                            .param("nome", "Sauvage")
                            .param("categoriaId", "1")
                            .param("size", "5")
                            .param("ordenacao", "estoqueAtual,desc"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].nome").value("Sauvage"))
                    .andExpect(jsonPath("$.content[0].estoqueAtual").value(12));
        }

        @Test
        @DisplayName("rejeita tamanho acima de 100 e campo de ordenação não permitido")
        void deveValidarPaginacaoEOrdenacao() throws Exception {
            mockMvc.perform(get("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .param("size", "101"))
                    .andExpect(status().isBadRequest());

            mockMvc.perform(get("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .param("ordenacao", "categoria.nome,asc"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-003: 401 sem header de autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(get("/produtos"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-PRODUTOS-004: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /produtos/id/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("CT-PRODUTOS-018/023: 200 + contrato JSON do produto")
        void deveRetornarProdutoExistente() throws Exception {
            long id = criarProdutoRetornandoId("Busca", CATEGORIA_PERFUME);

            mockMvc.perform(get("/produtos/id/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nome").exists())
                    .andExpect(jsonPath("$.precoVenda").exists())
                    .andExpect(jsonPath("$.fkCategoria").exists())
                    .andExpect(jsonPath("$.fkOrganizacao").exists());
        }

        @Test
        @DisplayName("CT-PRODUTOS-019: 404 quando produto não existe")
        void deveRetornar404QuandoNaoExiste() throws Exception {
            mockMvc.perform(get("/produtos/id/{id}", 999_999L)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-PRODUTOS-020: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(get("/produtos/id/{id}", 1L))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-PRODUTOS-021: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/produtos/id/{id}", 1L)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer fake"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-PRODUTOS-022: 400 quando ID não é numérico")
        void deveRetornar400QuandoIdInvalido() throws Exception {
            mockMvc.perform(get("/produtos/id/{id}", "id-invalido")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /produtos")
    class CriarProduto {

        @Test
        @DisplayName("CT-PRODUTOS-007/017: 201 + corpo seguindo contrato")
        void deveCriarProdutoComDadosValidos() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("Novo", CATEGORIA_PERFUME);

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").exists())
                    .andExpect(jsonPath("$.nome").value(req.getNome()))
                    .andExpect(jsonPath("$.marca").value(req.getMarca()))
                    .andExpect(jsonPath("$.precoVenda").value(req.getPrecoVenda()))
                    .andExpect(jsonPath("$.precoCompra").value(req.getPrecoCompra()))
                    .andExpect(jsonPath("$.volume").value(req.getVolume()))
                    .andExpect(jsonPath("$.genero").value("UNISSEX"))
                    .andExpect(jsonPath("$.medida").value("ML"))
                    .andExpect(jsonPath("$.estoqueAtual").value(15))
                    .andExpect(jsonPath("$.fkCategoria").value(req.getFkCategoria()))
                    .andExpect(jsonPath("$.categoriaNome").exists())
                    .andExpect(jsonPath("$.fkOrganizacao").exists());
        }

        @Test
        @DisplayName("volume é opcional no cadastro")
        void deveCriarProdutoSemVolume() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("SemVolume", CATEGORIA_PERFUME);
            req.setVolume(null);

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.volume").doesNotExist())
                    .andExpect(jsonPath("$.estoqueAtual").value(15));
        }

        @Test
        @DisplayName("CT-PRODUTOS-008: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(post("/produtos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-PRODUTOS-009: 400 quando corpo está vazio")
        void deveRetornar400QuandoCorpoVazio() throws Exception {
            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-010: 400 quando campos obrigatórios ausentes (sem nome)")
        void deveRetornar400QuandoCamposObrigatoriosAusentes() throws Exception {
            String semNome = "{\"marca\":\"X\",\"precoVenda\":10.0,\"volume\":50.0,\"fkCategoria\":1}";

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(semNome))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-011: 400 quando preço é negativo")
        void deveRetornar400QuandoPrecoNegativo() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("PrecoNeg", CATEGORIA_PERFUME);
            req.setPrecoVenda(-1.0);

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-011: 400 quando precoVenda é null")
        void deveRetornar400QuandoPrecoNulo() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("PrecoNull", CATEGORIA_PERFUME);
            req.setPrecoVenda(null);

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-012: 400 quando volume é negativo")
        void deveRetornar400QuandoVolumeNegativo() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("VolNeg", CATEGORIA_PERFUME);
            req.setVolume(-10.0);

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-013: 400 quando categoria não existe")
        void deveRetornar400QuandoCategoriaInexistente() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("CatInv", CATEGORIA_INEXISTENTE);

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-013: 400 quando fkCategoria é null")
        void deveRetornar400QuandoFkCategoriaNula() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("CatNull", null);

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-015: 400 quando tipo de dado é inválido (precoVenda como string)")
        void deveRetornar400QuandoTipoDeDadoInvalido() throws Exception {
            String invalido = "{\"nome\":\"X\",\"marca\":\"Y\",\"precoVenda\":\"abc\",\"volume\":10.0,\"fkCategoria\":1}";

            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalido))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-016: 400 quando JSON está malformado")
        void deveRetornar400QuandoJsonMalformado() throws Exception {
            mockMvc.perform(post("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\":\"X\","))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PUT /produtos/{id}")
    class AtualizarProduto {

        @Test
        @DisplayName("CT-PRODUTOS-024/035: 200 + corpo seguindo contrato")
        void deveAtualizarProdutoComDadosValidos() throws Exception {
            long id = criarProdutoRetornandoId("Antes", CATEGORIA_PERFUME);
            ProdutoRequestDTO update = buildRequestUnico("Depois", CATEGORIA_PERFUME);
            update.setPrecoVenda(999.99);

            mockMvc.perform(put("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.nome").value(update.getNome()))
                    .andExpect(jsonPath("$.precoVenda").value(999.99));
        }

        @Test
        @DisplayName("CT-PRODUTOS-025: 404 quando produto não existe")
        void deveRetornar404QuandoProdutoInexistente() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("X", CATEGORIA_PERFUME);

            mockMvc.perform(put("/produtos/{id}", 999_999L)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-PRODUTOS-026: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(put("/produtos/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-PRODUTOS-027: 400 quando corpo vazio")
        void deveRetornar400QuandoCorpoVazio() throws Exception {
            mockMvc.perform(put("/produtos/{id}", 1L)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-028: 400 quando campos obrigatórios ausentes")
        void deveRetornar400QuandoCamposObrigatoriosAusentes() throws Exception {
            long id = criarProdutoRetornandoId("CamposAus", CATEGORIA_PERFUME);
            String semNome = "{\"marca\":\"X\",\"precoVenda\":10.0,\"volume\":50.0,\"fkCategoria\":1}";

            mockMvc.perform(put("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(semNome))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-029: 400 quando ID não é numérico")
        void deveRetornar400QuandoIdInvalido() throws Exception {
            ProdutoRequestDTO req = buildRequestUnico("X", CATEGORIA_PERFUME);

            mockMvc.perform(put("/produtos/{id}", "id-invalido")
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-030: 400 quando JSON malformado")
        void deveRetornar400QuandoJsonMalformado() throws Exception {
            mockMvc.perform(put("/produtos/{id}", 1L)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\":"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-031: 400 quando preço é negativo")
        void deveRetornar400QuandoPrecoNegativo() throws Exception {
            long id = criarProdutoRetornandoId("UpdPrecoNeg", CATEGORIA_PERFUME);
            ProdutoRequestDTO req = buildRequestUnico("X", CATEGORIA_PERFUME);
            req.setPrecoVenda(-10.0);

            mockMvc.perform(put("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-032: 400 quando volume é negativo")
        void deveRetornar400QuandoVolumeNegativo() throws Exception {
            long id = criarProdutoRetornandoId("UpdVolNeg", CATEGORIA_PERFUME);
            ProdutoRequestDTO req = buildRequestUnico("X", CATEGORIA_PERFUME);
            req.setVolume(-1.0);

            mockMvc.perform(put("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-033: 400 quando categoria inválida na atualização")
        void deveRetornar400QuandoCategoriaInexistente() throws Exception {
            long id = criarProdutoRetornandoId("UpdCatInv", CATEGORIA_PERFUME);
            ProdutoRequestDTO req = buildRequestUnico("X", CATEGORIA_INEXISTENTE);

            mockMvc.perform(put("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("DELETE /produtos/{id}")
    class RemoverProduto {

        @Test
        @DisplayName("CT-PRODUTOS-036: 204 sem corpo")
        void deveRemoverProdutoExistente() throws Exception {
            long id = criarProdutoRetornandoId("Remover", CATEGORIA_PERFUME);

            mockMvc.perform(delete("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));
        }

        @Test
        @DisplayName("CT-PRODUTOS-037: 404 quando produto não existe")
        void deveRetornar404QuandoProdutoInexistente() throws Exception {
            mockMvc.perform(delete("/produtos/{id}", 999_999L)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-PRODUTOS-038: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(delete("/produtos/{id}", 1L))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-PRODUTOS-039: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(delete("/produtos/{id}", 1L)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer fake"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-PRODUTOS-040: 400 quando ID não é numérico")
        void deveRetornar400QuandoIdInvalido() throws Exception {
            mockMvc.perform(delete("/produtos/{id}", "id-invalido")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /produtos/busca")
    class BuscarPorNome {

        @Test
        @DisplayName("CT-PRODUTOS-042/049: 200 + lista compatível com termo")
        void deveBuscarPorTermoExistente() throws Exception {
            mockMvc.perform(get("/produtos/busca")
                            .param("nome", "Sauvage")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
                    .andExpect(jsonPath("$[0].nome", org.hamcrest.Matchers.containsStringIgnoringCase("sauvage")));
        }

        @Test
        @DisplayName("CT-PRODUTOS-043: 200 com correspondência parcial (case insensitive)")
        void deveBuscarComCorrespondenciaParcial() throws Exception {
            mockMvc.perform(get("/produtos/busca")
                            .param("nome", "sau")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
        }

        @Test
        @DisplayName("CT-PRODUTOS-044: 200 com lista vazia quando termo não casa nenhum produto")
        void deveRetornarListaVaziaSemMatch() throws Exception {
            mockMvc.perform(get("/produtos/busca")
                            .param("nome", "TermoQueNaoExisteEmNenhumProdutoXyz9999")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("CT-PRODUTOS-045: 400 quando parâmetro nome ausente")
        void deveRetornar400SemParametroNome() throws Exception {
            mockMvc.perform(get("/produtos/busca")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-046: 400 quando parâmetro nome vazio")
        void deveRetornar400ComNomeVazio() throws Exception {
            mockMvc.perform(get("/produtos/busca")
                            .param("nome", "")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-PRODUTOS-047: 401 sem autenticação")
        void deveRetornar401SemAutenticacao() throws Exception {
            mockMvc.perform(get("/produtos/busca").param("nome", "x"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CT-PRODUTOS-048: 401 com token inválido")
        void deveRetornar401ComTokenInvalido() throws Exception {
            mockMvc.perform(get("/produtos/busca")
                            .param("nome", "x")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer fake"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("Fluxos completos")
    class FluxosCompletos {

        @Test
        @DisplayName("CT-PRODUTOS-057: produto criado consta na listagem")
        void produtoCriadoConstaNaListagem() throws Exception {
            long id = criarProdutoRetornandoId("Fluxo1", CATEGORIA_PERFUME);

            MvcResult listResult = mockMvc.perform(get("/produtos").param("size", "100")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(listResult.getResponse().getContentAsString().contains("\"id\":" + id),
                    "Produto recém-criado deveria aparecer na listagem");
        }

        @Test
        @DisplayName("CT-PRODUTOS-058: produto criado retornado por GET /id/{id}")
        void produtoCriadoRetornadoPorId() throws Exception {
            long id = criarProdutoRetornandoId("Fluxo2", CATEGORIA_PERFUME);

            mockMvc.perform(get("/produtos/id/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id));
        }

        @Test
        @DisplayName("CT-PRODUTOS-059: produto criado presente em /produtos/busca")
        void produtoCriadoPresenteNaBuscaPorNome() throws Exception {
            JsonNode body = criarProdutoRetornandoBody("BuscaParc", CATEGORIA_PERFUME);
            String nomeCriado = body.get("__nomeEnviado").asText();
            String termoParcial = nomeCriado.substring(0, 8);

            mockMvc.perform(get("/produtos/busca")
                            .param("nome", termoParcial)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(content().string(org.hamcrest.Matchers.containsString(nomeCriado)));
        }

        @Test
        @DisplayName("CT-PRODUTOS-060: produto criado presente no filtro por categoria")
        void produtoCriadoPresenteNoFiltroPorCategoria() throws Exception {
            long id = criarProdutoRetornandoId("Fluxo4", CATEGORIA_DECANT);

            MvcResult result = mockMvc.perform(get("/produtos")
                            .param("categoriaId", String.valueOf(CATEGORIA_DECANT))
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(result.getResponse().getContentAsString().contains("\"id\":" + id),
                    "Produto criado na categoria Decant deveria aparecer no filtro da categoria");
        }

        @Test
        @DisplayName("CT-PRODUTOS-061: dados atualizados refletem em GET /id/{id}")
        void atualizacaoRefleteNaConsulta() throws Exception {
            long id = criarProdutoRetornandoId("AntesUpd", CATEGORIA_PERFUME);
            ProdutoRequestDTO update = buildRequestUnico("DepoisUpd", CATEGORIA_PERFUME);

            mockMvc.perform(put("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/produtos/id/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value(update.getNome()));
        }

        @Test
        @DisplayName("CT-PRODUTOS-062: produto atualizado encontrado por nome após PUT")
        void atualizacaoRefleteNaBuscaPorNome() throws Exception {
            long id = criarProdutoRetornandoId("OrigNome", CATEGORIA_PERFUME);
            ProdutoRequestDTO update = buildRequestUnico("NovoNome", CATEGORIA_PERFUME);

            mockMvc.perform(put("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/produtos/busca")
                            .param("nome", "NovoNome")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(content().string(org.hamcrest.Matchers.containsString(update.getNome())));
        }

        @Test
        @DisplayName("CT-PRODUTOS-063: produto atualizado para nova categoria aparece no filtro da nova categoria")
        void atualizacaoRefleteNoFiltroPorCategoria() throws Exception {
            long id = criarProdutoRetornandoId("CatUpd", CATEGORIA_PERFUME);
            ProdutoRequestDTO update = buildRequestUnico("CatUpdNova", CATEGORIA_DECANT);

            mockMvc.perform(put("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(update)))
                    .andExpect(status().isOk());

            MvcResult result = mockMvc.perform(get("/produtos")
                            .param("categoriaId", String.valueOf(CATEGORIA_DECANT))
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(result.getResponse().getContentAsString().contains("\"id\":" + id),
                    "Produto após atualização de categoria deveria aparecer na nova categoria");
        }

        @Test
        @DisplayName("CT-PRODUTOS-041/064: produto inativo continua acessivel para rastreabilidade")
        void produtoRemovidoContinuaAcessivelNaConsulta() throws Exception {
            long id = criarProdutoRetornandoId("RemBusca", CATEGORIA_PERFUME);

            mockMvc.perform(delete("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            mockMvc.perform(get("/produtos/id/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(0));
        }

        @Test
        @DisplayName("CT-PRODUTOS-065: produto removido não consta na listagem")
        void produtoRemovidoAusenteDaListagem() throws Exception {
            long id = criarProdutoRetornandoId("RemList", CATEGORIA_PERFUME);

            mockMvc.perform(delete("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            MvcResult listResult = mockMvc.perform(get("/produtos")
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(!listResult.getResponse().getContentAsString().contains("\"id\":" + id + ","),
                    "Produto removido não deveria mais constar na listagem");
        }

        @Test
        @DisplayName("CT-PRODUTOS-066: produto removido ausente da busca por nome")
        void produtoRemovidoAusenteDaBuscaPorNome() throws Exception {
            JsonNode body = criarProdutoRetornandoBody("RemBuscaNome", CATEGORIA_PERFUME);
            long id = body.get("id").asLong();
            String nome = body.get("__nomeEnviado").asText();

            mockMvc.perform(delete("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            MvcResult result = mockMvc.perform(get("/produtos/busca")
                            .param("nome", nome)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(!result.getResponse().getContentAsString().contains(nome),
                    "Produto removido não deveria aparecer na busca por nome");
        }

        @Test
        @DisplayName("CT-PRODUTOS-067: produto removido ausente do filtro por categoria")
        void produtoRemovidoAusenteDoFiltroPorCategoria() throws Exception {
            long id = criarProdutoRetornandoId("RemCat", CATEGORIA_DECANT);

            mockMvc.perform(delete("/produtos/{id}", id)
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isNoContent());

            MvcResult result = mockMvc.perform(get("/produtos")
                            .param("categoriaId", String.valueOf(CATEGORIA_DECANT))
                            .header(HttpHeaders.AUTHORIZATION, bearer()))
                    .andExpect(status().isOk()).andReturn();
            assertTrue(!result.getResponse().getContentAsString().contains("\"id\":" + id + ","),
                    "Produto removido não deveria mais aparecer no filtro de categoria");
        }
    }
}
