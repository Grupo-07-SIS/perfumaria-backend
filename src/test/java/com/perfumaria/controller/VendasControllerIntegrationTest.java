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
@WithMockUser(username = "admin@perfumaria.com", roles = "ADMIN")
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

        @Test
        @Transactional
        @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
        void funcionarioPodeRegistrarVenda() throws Exception {
                mockMvc.perform(get("/vendas")).andExpect(status().isForbidden());
                mockMvc.perform(get("/vendas/1")).andExpect(status().isForbidden());
                mockMvc.perform(get("/vendas/itens-busca").param("nome", "Sauvage"))
                        .andExpect(status().isOk());
                mockMvc.perform(post("/vendas")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("""
                                                        {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL",
                                                         "itens":[{"produtoId":1,"quantidade":1}]}
                                                        """))
                                .andExpect(status().isCreated());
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
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from Venda where idVenda = ? and dataHoraVenda is not null", Integer.class, vendaId));
        mockMvc.perform(get("/vendas/{id}", vendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dataHora").isNotEmpty())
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
                .andExpect(jsonPath("$.totalElements").value(33))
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
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.content[0].tipoVenda").value("ONLINE"))
                .andExpect(jsonPath("$.content[0].canalVendaOnline").value("WHATSAPP"));
    }

    @Test
    @DisplayName("deve filtrar vendas finalizadas")
    void deveFiltrarFinalizadas() throws Exception {
        mockMvc.perform(get("/vendas").param("vendaFinalizada", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(20))
                .andExpect(jsonPath("$.content[0].status").value("FINALIZADA"))
                .andExpect(jsonPath("$.content[1].status").value("FINALIZADA"));
    }

    @Test
    @DisplayName("deve filtrar vendas canceladas")
    void deveFiltrarCanceladas() throws Exception {
        mockMvc.perform(get("/vendas").param("vendaCancelada", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.content[0].status").value("CANCELADA"));
    }

    @Test
    @DisplayName("deve filtrar pelo nome do cliente sem diferenciar maiúsculas")
    void deveFiltrarPorNomeCliente() throws Exception {
        mockMvc.perform(get("/vendas").param("nomeCliente", "maria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(10))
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

    @Test
    void deveTerNovasVendasComItensETotaisConsistentes() throws Exception {
        assertEquals(0, jdbcTemplate.queryForObject("""
                select count(*) from Venda
                where tipo is null or tipo not in
                    ('Pix', 'Cartão de crédito', 'Cartão de débito', 'Dinheiro', 'Transferência bancária')
                """, Integer.class));
        assertEquals(5, jdbcTemplate.queryForObject(
                "select count(distinct tipo) from Venda", Integer.class));
        assertEquals(29, jdbcTemplate.queryForObject(
                "select count(*) from Venda where dataVenda >= '2026-05-01'", Integer.class));
        assertEquals(34, jdbcTemplate.queryForObject("""
                select count(*) from ItensVenda i
                join Venda v on v.idVenda = i.fkVenda
                where v.dataVenda >= '2026-05-01'
                """, Integer.class));
        assertEquals(0, jdbcTemplate.queryForObject("""
                select count(*) from Venda v
                where v.dataVenda >= '2026-05-01'
                  and (abs(v.subtotal - coalesce(
                      (select sum(i.precoTotal) from ItensVenda i where i.fkVenda = v.idVenda), 0)) > 0.001
                      or abs(v.valorTotal - v.subtotal) > 0.001)
                """, Integer.class));
        assertEquals(0, jdbcTemplate.queryForObject("""
                select count(*) from ItensVenda i
                join Venda v on v.idVenda = i.fkVenda
                where v.dataVenda >= '2026-05-01'
                  and (i.nomeItem is null or i.tipoItem is null or i.valorUnitario is null
                       or abs(i.precoTotal - i.quantidade * i.valorUnitario) > 0.001
                       or (i.tipoItem <> 'PRODUTO' and i.volumeMl is null))
                """, Integer.class));

        mockMvc.perform(get("/vendas").param("nomeCliente", "maria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].dataVenda").value("2026-10-09"))
                .andExpect(jsonPath("$.content[0].forma").value("Pix"))
                .andExpect(jsonPath("$.content[0].itens.length()").value(1))
                .andExpect(jsonPath("$.content[0].itens[0].produtoNome").value("Algodão e Baunilha"));
        mockMvc.perform(get("/vendas").param("nomeCliente", "ana"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].dataVenda").value("2026-10-08"))
                .andExpect(jsonPath("$.content[0].itens[0].tipoItem").value("PRODUTO"))
                .andExpect(jsonPath("$.content[0].itens[0].valorUnitario").value(329.90));
    }
}