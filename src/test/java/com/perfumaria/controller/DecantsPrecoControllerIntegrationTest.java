package com.perfumaria.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.decantspreco.DecantsPrecoRequestDTO;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Produto;
import com.perfumaria.repository.TipoProdutoRepository;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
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

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class DecantsPrecoControllerIntegrationTest {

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

    private MockMvc mockMvc;
    private String authorization;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        authorization = "Bearer " + login();
    }

        @Test
        @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
        void funcionarioPodeConsultarMasNaoPodeCriarEditarOuExcluirPrecos() throws Exception {
                DecantsPrecoRequestDTO request = request(1L, "25.00");
                String body = objectMapper.writeValueAsString(request);

                mockMvc.perform(get("/decants")).andExpect(status().isOk());
                mockMvc.perform(post("/decants").contentType(MediaType.APPLICATION_JSON).content(body))
                                .andExpect(status().isForbidden());
                mockMvc.perform(put("/decants/1").contentType(MediaType.APPLICATION_JSON).content(body))
                                .andExpect(status().isForbidden());
                mockMvc.perform(delete("/decants/1")).andExpect(status().isForbidden());
        }

    @Test
    void deveExecutarCrudComFiltroPaginado() throws Exception {
        Long perfumeId = criarPerfume();
        DecantsPrecoRequestDTO request = request(perfumeId, "25.00");

        MvcResult criacao = mockMvc.perform(post("/decants")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfumeId").value(perfumeId))
                .andExpect(jsonPath("$.perfumeNome").isString())
                .andExpect(jsonPath("$.produtoId").doesNotExist())
                .andReturn();
        long id = objectMapper.readTree(criacao.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/decants")
                        .param("page", "0")
                        .param("size", "20")
                        .param("perfumeId", perfumeId.toString())
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].perfumeId").value(perfumeId));

        mockMvc.perform(get("/decants/" + id)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        request = request(perfumeId, "29.90");
        mockMvc.perform(put("/decants/" + id)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preco2ml").value(29.90));

        mockMvc.perform(delete("/decants/" + id)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/decants/" + id)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound());
    }

        @Test
        void deveFiltrarPaginaPorNomeDoPerfumeComBuscaIgnoreCase() throws Exception {
                String termoUnico = UUID.randomUUID().toString().substring(0, 8);
                Long perfumeEncontradoId = criarPerfume("Essencia " + termoUnico.toUpperCase());
                Long outroPerfumeId = criarPerfume("Essencia sem correspondencia");
                criarDecant(perfumeEncontradoId);
                criarDecant(outroPerfumeId);

                mockMvc.perform(get("/decants")
                                                .param("page", "0")
                                                .param("size", "10")
                                                .param("busca", termoUnico.toLowerCase())
                                                .header(HttpHeaders.AUTHORIZATION, authorization))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.number").value(0))
                                .andExpect(jsonPath("$.size").value(10))
                                .andExpect(jsonPath("$.totalElements").value(1))
                                .andExpect(jsonPath("$.content[0].perfumeId").value(perfumeEncontradoId));
        }

    @Test
    void deveValidarPaginacaoERequest() throws Exception {
        mockMvc.perform(get("/decants").param("page", "-1")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/decants").param("size", "101")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/decants")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    private String login() throws Exception {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("admin@perfumaria.com");
        request.setSenha("admin123");
        MvcResult resultado = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(resultado.getResponse().getContentAsString())
                .get("accessToken").asText();
    }

    private Long criarPerfume() {
                return criarPerfume("Perfume " + UUID.randomUUID().toString().substring(0, 8));
        }

        private Long criarPerfume(String nome) {
        Categoria categoria = categoriaRepository.findByNomeIgnoreCase("Amadeirados").orElseThrow();
        Organizacao organizacao = new Organizacao();
        organizacao.setIdOrganizacao(1L);
        Produto perfume = new Produto();
                perfume.setNome(nome);
        perfume.setMarca("Marca Teste");
        perfume.setPrecoVenda(299.90);
        perfume.setPrecoPago(150.0);
        perfume.setDataCadastro(LocalDate.now());
        perfume.setStatus(1);
        perfume.setEstoqueAtual(0);
        perfume.setVolume(100.0);
        perfume.setMedida("ml");
        perfume.setCategoria(categoria);
        perfume.setTipoProduto(tipoProdutoRepository.findByCodigoIgnoreCase("PERFUME").orElseThrow());
        perfume.setOrganizacao(organizacao);
        return produtoRepository.save(perfume).getIdProduto();
    }

        private void criarDecant(Long perfumeId) throws Exception {
                mockMvc.perform(post("/decants")
                                                .header(HttpHeaders.AUTHORIZATION, authorization)
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(request(perfumeId, "25.00"))))
                                .andExpect(status().isCreated());
        }

    private DecantsPrecoRequestDTO request(Long perfumeId, String preco2ml) {
        DecantsPrecoRequestDTO request = new DecantsPrecoRequestDTO();
        request.setPerfumeId(perfumeId);
        request.setPreco2ml(new BigDecimal(preco2ml));
        request.setPreco3ml(new BigDecimal("35.00"));
        request.setPreco5ml(new BigDecimal("50.00"));
        request.setPreco10ml(new BigDecimal("90.00"));
        return request;
    }
}
