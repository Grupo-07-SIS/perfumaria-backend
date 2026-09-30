package com.perfumaria.controller;

import static org.hamcrest.Matchers.closeTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
@DisplayName("VendasController - Testes de Integração")
class VendasControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 12.50})
    @Transactional
    void devePersistirFreteEnviadoNoPostERetornarNoGet(double frete) throws Exception {
        mockMvc.perform(post("/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"SITE",
                             "tipoDesconto":"VALOR","desconto":10,"frete":%s,
                             "itens":[{"produtoId":1,"quantidade":1}]}
                            """.formatted(Double.toString(frete))))
                .andExpect(status().isCreated());

        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        mockMvc.perform(get("/vendas/{id}", vendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.frete").value(frete))
                .andExpect(jsonPath("$.subtotal").value(599.90))
                .andExpect(jsonPath("$.valorFinal").value(closeTo(589.90 + frete, 0.001)))
                .andExpect(jsonPath("$.itens[0].produtoNome").value("Sauvage"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(1));

            mockMvc.perform(get("/vendas").param("tipoVenda", "ONLINE").param("canalVendaOnline", "SITE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == " + vendaId + ")].itens[0].produtoNome").value(org.hamcrest.Matchers.contains("Sauvage")))
                .andExpect(jsonPath("$.content[?(@.id == " + vendaId + ")].itens[0].quantidade").value(org.hamcrest.Matchers.contains(1)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ONLINE", "PRESENCIAL"})
    @Transactional
    void deveRejeitarFreteInvalidoSemCriarVenda(String tipoVenda) throws Exception {
        Long totalAntes = jdbcTemplate.queryForObject("select count(*) from Venda", Long.class);
        double frete = tipoVenda.equals("ONLINE") ? -1.0 : 12.50;
        mockMvc.perform(post("/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"clienteId":1,"tipoVenda":"%s","canalVendaOnline":"SITE","frete":%s,
                             "itens":[{"produtoId":1,"quantidade":1}]}
                            """.formatted(tipoVenda, Double.toString(frete))))
                .andExpect(status().isBadRequest());
        assertEquals(totalAntes, jdbcTemplate.queryForObject("select count(*) from Venda", Long.class));
    }

    @Test
    @DisplayName("deve listar vendas como página com defaults")
    void deveListarComPaginacaoPadrao() throws Exception {
        mockMvc.perform(get("/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.content[0].tipoVenda").exists())
                .andExpect(jsonPath("$.content[0].status").exists())
                .andExpect(jsonPath("$.content[0].tipoDesconto").exists());
    }

    @Test
    @DisplayName("deve filtrar vendas online por canal")
    void deveFiltrarPorTipoECanal() throws Exception {
        mockMvc.perform(get("/vendas")
                        .param("tipoVenda", "ONLINE")
                        .param("canalVendaOnline", "WHATSAPP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tipoVenda").value("ONLINE"))
                .andExpect(jsonPath("$.content[0].canalVendaOnline").value("WHATSAPP"));
    }

    @Test
    @DisplayName("deve filtrar vendas finalizadas")
    void deveFiltrarFinalizadas() throws Exception {
        mockMvc.perform(get("/vendas").param("vendaFinalizada", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].status").value("FINALIZADA"))
                .andExpect(jsonPath("$.content[1].status").value("FINALIZADA"));
    }

    @Test
    @DisplayName("deve filtrar vendas canceladas")
    void deveFiltrarCanceladas() throws Exception {
        mockMvc.perform(get("/vendas").param("vendaCancelada", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].status").value("CANCELADA"));
    }

    @Test
    @DisplayName("deve filtrar pelo nome do cliente sem diferenciar maiúsculas")
    void deveFiltrarPorNomeCliente() throws Exception {
        mockMvc.perform(get("/vendas").param("nomeCliente", "maria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].clienteNome").value("Maria Silva"));
    }

    @Test
    @DisplayName("deve rejeitar filtros de status conflitantes")
    void deveRejeitarStatusConflitantes() throws Exception {
        mockMvc.perform(get("/vendas")
                        .param("vendaFinalizada", "true")
                        .param("vendaCancelada", "true"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("deve aceitar size máximo e rejeitar valor acima dele")
    void deveValidarLimiteDaPagina() throws Exception {
        mockMvc.perform(get("/vendas").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));

        mockMvc.perform(get("/vendas").param("size", "101"))
                .andExpect(status().isBadRequest());
    }
}