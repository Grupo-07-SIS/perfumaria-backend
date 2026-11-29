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
import org.springframework.security.test.context.support.WithAnonymousUser;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import com.perfumaria.model.TipoVenda;
import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.StatusVenda;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@SpringBootTest
@ActiveProfiles("test")
@WithMockUser(username = "admin@perfumaria.com", roles = "ADMIN")
@DisplayName("VendasController - Testes de Integração")
class VendasControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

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
    @ValueSource(strings = {"SITE", "WHATSAPP"})
    @Transactional
    @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
    void funcionarioPodeConsultarEFinalizarSomentePedidosOnline(String canal) throws Exception {
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"%s",
                 "itens":[{"produtoId":1,"quantidade":1}]}
                """.formatted(canal))).andExpect(status().isCreated());
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        mockMvc.perform(get("/vendas/pedidos-online")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.tipoVenda == 'PRESENCIAL')]").isEmpty());
        mockMvc.perform(get("/vendas/pedidos-online/{id}", vendaId)).andExpect(status().isOk());
        String request = "WHATSAPP".equals(canal) ? "{\"codigoRastreio\":\"BR123456789BR\"}" : "{}";
        mockMvc.perform(patch("/vendas/pedidos-online/{id}/finalizar", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("FINALIZADA"));
        mockMvc.perform(patch("/vendas/{id}", vendaId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CANCELADA\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", vendaId)).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"codigoRastreio\":\"   \"}"})
    @Transactional
    void finalizaWhatsAppSemRastreioEPermiteEditarDepois(String request) throws Exception {
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"WHATSAPP",
                 "itens":[{"produtoId":1,"quantidade":1}]}
                """)).andExpect(status().isCreated());
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        Integer estoque = jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class);
        mockMvc.perform(patch("/vendas/pedidos-online/{id}/finalizar", vendaId)
                        .with(user("admin@perfumaria.com").roles("FUNCIONARIO"))
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("FINALIZADA"))
                .andExpect(jsonPath("$.codigoRastreio").doesNotExist());
        for (String codigo : List.of("BR123456789BR", "NOVO123456789")) {
            mockMvc.perform(patch("/vendas/{id}", vendaId).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"codigoRastreio\":\" " + codigo + " \"}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.codigoRastreio").value(codigo));
        }
        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", vendaId)).andExpect(status().isNoContent());
        mockMvc.perform(get("/vendas/{id}", vendaId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoRastreio").doesNotExist())
                .andExpect(jsonPath("$.status").value("FINALIZADA"));
        assertEquals(estoque, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
    void funcionarioNaoPodeFinalizarPedidoCancelado() throws Exception {
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"SITE",
                 "itens":[{"produtoId":1,"quantidade":1}]}
                """))
                .andExpect(status().isCreated());
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        jdbcTemplate.update("update Venda set status = 'CANCELADA' where idVenda = ?", vendaId);
        entityManager.clear();
        mockMvc.perform(patch("/vendas/pedidos-online/{id}/finalizar", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        assertEquals("CANCELADA", jdbcTemplate.queryForObject("select status from Venda where idVenda = ?", String.class, vendaId));
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
    void funcionarioNaoPodeAcessarPedidoDeOutraOrganizacao() throws Exception {
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"SITE",
                 "itens":[{"produtoId":1,"quantidade":1}]}
                """))
                .andExpect(status().isCreated());
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        jdbcTemplate.update("insert into Organizacao (nome, limite) values ('Outra organizacao teste', 10)");
        Long organizacaoId = jdbcTemplate.queryForObject("select max(idOrganizacao) from Organizacao", Long.class);
        jdbcTemplate.update("update Venda set fkOrganizacao = ? where idVenda = ?", organizacaoId, vendaId);
        entityManager.clear();
        mockMvc.perform(get("/vendas/pedidos-online/{id}", vendaId)).andExpect(status().isNotFound());
        mockMvc.perform(patch("/vendas/pedidos-online/{id}/finalizar", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
        assertEquals("PENDENTE", jdbcTemplate.queryForObject("select status from Venda where idVenda = ?", String.class, vendaId));
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
    void funcionarioNaoPodeFinalizarPresencialPelaRotaOperacional() throws Exception {
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL","itens":[{"produtoId":1,"quantidade":1}]}
                """))
                .andExpect(status().isCreated());
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        mockMvc.perform(get("/vendas/pedidos-online/{id}", vendaId)).andExpect(status().isNotFound());
        mockMvc.perform(patch("/vendas/pedidos-online/{id}/finalizar", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "FUNCIONARIO"})
    @Transactional
    void deveFinalizarVendaPresencialNoCadastroParaAmbosOsPerfis(String perfil) throws Exception {
        mockMvc.perform(post("/vendas")
                        .with(user("admin@perfumaria.com").roles(perfil))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL",
                             "itens":[{"produtoId":1,"quantidade":1}]}
                            """))
                .andExpect(status().isCreated());
        entityManager.flush();
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        assertEquals("FINALIZADA", jdbcTemplate.queryForObject(
                "select status from Venda where idVenda = ?", String.class, vendaId));
    }

    @Test
    @Transactional
    void deveRejeitarStatusPendenteParaVendaPresencial() throws Exception {
        mockMvc.perform(post("/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL",
                             "itens":[{"produtoId":1,"quantidade":1}]}
                            """))
                .andExpect(status().isCreated());
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PENDENTE\"}"))
                .andExpect(status().isBadRequest());
        entityManager.flush();
        assertEquals("FINALIZADA", jdbcTemplate.queryForObject(
                "select status from Venda where idVenda = ?", String.class, vendaId));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PRESENCIAL", "ONLINE"})
    @Transactional
    void deveReservarEstoqueNoCadastroSemDependerDoCanal(String tipoVenda) throws Exception {
        int estoqueAntes = jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class);
        String canal = "ONLINE".equals(tipoVenda) ? ",\"canalVendaOnline\":\"SITE\"" : "";
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"%s"%s,"itens":[{"produtoId":1,"quantidade":2}]}
                """.formatted(tipoVenda, canal))).andExpect(status().isCreated());
        entityManager.flush();
        assertEquals(estoqueAntes - 2, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        assertEquals(Boolean.TRUE, jdbcTemplate.queryForObject("select estoqueReservado from Venda where idVenda = ?", Boolean.class, vendaId));
    }

    @Test
    @Transactional
    void deveSomarItensRepetidosEImpedirVendaAcimaDoEstoque() throws Exception {
        jdbcTemplate.update("update Produto set estoqueAtual = 2 where idProduto = 1");
        Long vendasAntes = jdbcTemplate.queryForObject("select count(*) from Venda", Long.class);
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL",
                 "itens":[{"produtoId":1,"quantidade":2},{"produtoId":1,"quantidade":1}]}
                """))
                .andExpect(status().isBadRequest());
        entityManager.flush();
        assertEquals(2, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
        assertEquals(vendasAntes, jdbcTemplate.queryForObject("select count(*) from Venda", Long.class));
    }

    @Test
    @Transactional
    void deveDevolverReservaUmaVezAoCancelarEValidarReativacao() throws Exception {
        int estoqueAntes = jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class);
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"SITE",
                 "itens":[{"produtoId":1,"quantidade":2}]}
                """))
                .andExpect(status().isCreated());
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        mockMvc.perform(patch("/vendas/{id}", vendaId).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"FINALIZADA\"}"))
                .andExpect(status().isOk());
        assertEquals(estoqueAntes - 2, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
        for (int tentativa = 0; tentativa < 2; tentativa++) {
            mockMvc.perform(patch("/vendas/{id}", vendaId).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"CANCELADA\"}"))
                    .andExpect(status().isOk());
            entityManager.flush();
            assertEquals(estoqueAntes, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
        }
        mockMvc.perform(patch("/vendas/{id}", vendaId).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PENDENTE\"}"))
                .andExpect(status().isOk());
        entityManager.flush();
        assertEquals(estoqueAntes - 2, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
    }

    @Test
    @Transactional
    void deveVenderFracionadosSemConsiderarEstoqueDoFrascoCompleto() throws Exception {
        jdbcTemplate.update("update Produto set estoqueAtual = 0 where idProduto in (1, 4)");
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL",
                 "itens":[{"produtoId":1002,"quantidade":20},{"produtoId":6010,"quantidade":20}]}
                """))
                .andExpect(status().isCreated());
        entityManager.flush();
        assertEquals(0, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
        assertEquals(0, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 4", Integer.class));
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        assertEquals(Boolean.FALSE, jdbcTemplate.queryForObject("select estoqueReservado from Venda where idVenda = ?", Boolean.class, vendaId));
    }

    @Test
    @Transactional
    void deveBuscarERegistrarFracionadoPorProdutoBaseEVolume() throws Exception {
        String nome = jdbcTemplate.queryForObject("select nome from Produto where idProduto = 1", String.class);
        mockMvc.perform(get("/vendas/itens-busca").param("nome", nome))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.produtoBaseId == 1 && @.volumeMl == 2 && @.tipoProduto == 'PERFUME')]").isNotEmpty());
        int estoque = jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class);
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL",
                 "itens":[{"produtoId":1,"volumeMl":2,"quantidade":1}]}
                """))
                .andExpect(status().isCreated());
        entityManager.flush();
        assertEquals(estoque, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        mockMvc.perform(get("/vendas/{id}", vendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].tipoItem").value("DECANT"))
                .andExpect(jsonPath("$.itens[0].volumeMl").value(2));
    }

        @Test
        void deveImpedirDuasVendasSimultaneasDaUltimaUnidade() throws Exception {
                int estoqueAntes = jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class);
                long ultimaVenda = jdbcTemplate.queryForObject("select coalesce(max(idVenda), 0) from Venda", Long.class);
                jdbcTemplate.update("update Produto set estoqueAtual = 1 where idProduto = 1");
                CountDownLatch inicio = new CountDownLatch(1);
                try (var executor = Executors.newFixedThreadPool(2)) {
                        var requisicoes = List.of(1, 2).stream().map(tentativa -> executor.submit(() -> {
                                inicio.await(5, TimeUnit.SECONDS);
                                return mockMvc.perform(post("/vendas")
                                                                .with(user("admin@perfumaria.com").roles("ADMIN"))
                                                                .contentType(MediaType.APPLICATION_JSON).content("""
                                                                        {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL",
                                                                         "itens":[{"produtoId":1,"quantidade":1}]}
                                                                        """))
                                                .andReturn().getResponse().getStatus();
                        })).toList();
                        inicio.countDown();
                        List<Integer> respostas = List.of(requisicoes.get(0).get(15, TimeUnit.SECONDS), requisicoes.get(1).get(15, TimeUnit.SECONDS));
                        assertEquals(1, respostas.stream().filter(resposta -> resposta == 201).count());
                        assertEquals(1, respostas.stream().filter(resposta -> resposta == 400).count());
                        assertEquals(0, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
                        assertEquals(1, jdbcTemplate.queryForObject("select count(*) from Venda where idVenda > ?", Integer.class, ultimaVenda));
                } finally {
                        jdbcTemplate.update("delete from ItensVenda where fkVenda > ?", ultimaVenda);
                        jdbcTemplate.update("delete from Venda where idVenda > ?", ultimaVenda);
                        jdbcTemplate.update("update Produto set estoqueAtual = ? where idProduto = 1", estoqueAntes);
                }
        }

        @Test
        @Transactional
        void naoDeveDevolverEstoqueDeVendaLegadaSemReserva() throws Exception {
                int estoqueAntes = jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class);
                mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                                {"clienteId":1,"forma":"Pix","tipoVenda":"PRESENCIAL",
                                 "itens":[{"produtoId":1,"quantidade":1}]}
                                """))
                                .andExpect(status().isCreated());
                Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
                jdbcTemplate.update("update Venda set estoqueReservado = false where idVenda = ?", vendaId);
                jdbcTemplate.update("update Produto set estoqueAtual = ? where idProduto = 1", estoqueAntes);
                entityManager.clear();
                mockMvc.perform(patch("/vendas/{id}", vendaId).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"CANCELADA\"}"))
                                .andExpect(status().isOk());
                entityManager.flush();
                assertEquals(estoqueAntes, jdbcTemplate.queryForObject("select estoqueAtual from Produto where idProduto = 1", Integer.class));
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
                .andExpect(jsonPath("$.dataHoraVenda").isNotEmpty())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.frete").value(frete))
                .andExpect(jsonPath("$.subtotal").value(599.90))
                .andExpect(jsonPath("$.valorFinal").value(closeTo(589.90 + frete, 0.001)))
                .andExpect(jsonPath("$.itens[0].produtoNome").value("Sauvage"))
                .andExpect(jsonPath("$.itens[0].categoriaNome").value("Amadeirados"))
                .andExpect(jsonPath("$.itens[0].quantidade").value(1));

            mockMvc.perform(get("/vendas").param("tipoVenda", "ONLINE").param("canalVendaOnline", "SITE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == " + vendaId + ")].itens[0].produtoNome").value(org.hamcrest.Matchers.contains("Sauvage")))
                .andExpect(jsonPath("$.content[?(@.id == " + vendaId + ")].itens[0].quantidade").value(org.hamcrest.Matchers.contains(1)));
    }

    @Test
    @Transactional
    void deveSalvarCodigoRastreioEFinalizarVendaWhatsApp() throws Exception {
        mockMvc.perform(post("/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"WHATSAPP",
                             "itens":[{"produtoId":1,"quantidade":1}]}
                            """))
                .andExpect(status().isCreated());

        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        assertEquals("PENDENTE", jdbcTemplate.queryForObject(
                "select status from Venda where idVenda = ?", String.class, vendaId));
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"codigoRastreio":"BR123456789XX","status":"FINALIZADA"}
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoRastreio").value("BR123456789XX"))
                .andExpect(jsonPath("$.status").value("FINALIZADA"));

        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from Venda where idVenda = ? and codigoRastreio = ? and status = ?",
                Integer.class, vendaId, "BR123456789XX", "FINALIZADA"));
    }

    @Test
    @Transactional
    void deveRejeitarCodigoRastreioParaVendaQueNaoSejaWhatsApp() throws Exception {
        mockMvc.perform(post("/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"SITE",
                             "itens":[{"produtoId":1,"quantidade":1}]}
                            """))
                .andExpect(status().isCreated());

        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"codigoRastreio":"BR123456789XX","status":"FINALIZADA"}
                            """))
                .andExpect(status().isBadRequest());

        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from Venda where idVenda = ? and codigoRastreio is null and status = ?",
                Integer.class, vendaId, "PENDENTE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"FINALIZADA", "PENDENTE"})
    @Transactional
    void deveRemoverRastreioSemAlterarVendaInclusiveLegada(String statusVenda) throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        jdbcTemplate.update("update Venda set status = ?, codigoRastreio = ? where idVenda = ?",
                statusVenda, "BR123456789XX", vendaId);
        Double totalAntes = jdbcTemplate.queryForObject(
                "select valorTotal from Venda where idVenda = ?", Double.class, vendaId);
        Integer itensAntes = jdbcTemplate.queryForObject(
                "select count(*) from ItensVenda where fkVenda = ?", Integer.class, vendaId);

        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", vendaId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/vendas/{id}", vendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoRastreio").doesNotExist())
                .andExpect(jsonPath("$.status").value(statusVenda))
                .andExpect(jsonPath("$.tipoVenda").value("ONLINE"))
                .andExpect(jsonPath("$.canalVendaOnline").value("WHATSAPP"))
                .andExpect(jsonPath("$.valorTotal").value(totalAntes))
                .andExpect(jsonPath("$.itens.length()").value(itensAntes));
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from Venda where idVenda = ? and codigoRastreio is null",
                Integer.class, vendaId));

        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", vendaId))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from Venda where idVenda = ? and codigoRastreio is null",
                Integer.class, vendaId));
    }

    @Test
    @Transactional
    void deveRemoverRastreioJaAusente() throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", vendaId))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from Venda where idVenda = ? and codigoRastreio is null and status = 'PENDENTE'",
                Integer.class, vendaId));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"codigoRastreio\":\"BR123456789XX\"}",
            "{\"codigoRastreio\":\"BR123456789XX\",\"status\":\"PENDENTE\"}",
            "{\"codigoRastreio\":\"BR123456789XX\",\"status\":\"CANCELADA\"}",
            "{\"codigoRastreio\":\"   \",\"status\":\"FINALIZADA\"}"
    })
    @Transactional
    void deveRejeitarAdicaoDeRastreioInvalido(String payload) throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from Venda where idVenda = ? and codigoRastreio is null and status = 'PENDENTE'",
                Integer.class, vendaId));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"tipoPagamento\":\"Dinheiro\"}", "{\"codigoRastreio\":null}"})
    @Transactional
    void deveRejeitarPatchQueMantemPendenteComRastreioLegado(String payload) throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        jdbcTemplate.update("update Venda set codigoRastreio = 'BR123456789XX' where idVenda = ?", vendaId);
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject("""
                select count(*) from Venda where idVenda = ?
                and codigoRastreio = 'BR123456789XX' and status = 'PENDENTE' and tipo = 'Pix'
                """, Integer.class, vendaId));
    }

    @Test
    @Transactional
    void deveFinalizarVendaPendenteComRastreioLegado() throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        jdbcTemplate.update("update Venda set codigoRastreio = 'BR123456789XX' where idVenda = ?", vendaId);
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"FINALIZADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoRastreio").value("BR123456789XX"))
                .andExpect(jsonPath("$.status").value("FINALIZADA"));
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject("""
                select count(*) from Venda where idVenda = ?
                and codigoRastreio = 'BR123456789XX' and status = 'FINALIZADA'
                """, Integer.class, vendaId));
    }

    @Test
    @Transactional
    void devePermitirAdicionarEAtualizarRastreioEmVendaJaFinalizada() throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        jdbcTemplate.update("update Venda set status = 'FINALIZADA' where idVenda = ?", vendaId);
        for (String codigo : new String[]{"BR123456789XX", "BR987654321XX"}) {
            mockMvc.perform(patch("/vendas/{id}", vendaId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"codigoRastreio\":\" " + codigo + " \"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.codigoRastreio").value(codigo))
                    .andExpect(jsonPath("$.status").value("FINALIZADA"));
            entityManager.flush();
            entityManager.clear();
            assertEquals(codigo, jdbcTemplate.queryForObject(
                    "select codigoRastreio from Venda where idVenda = ?", String.class, vendaId));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"status\":\"PENDENTE\"}", "{\"status\":\"CANCELADA\"}",
            "{\"tipoVenda\":\"PRESENCIAL\"}", "{\"canalVendaOnline\":\"SITE\"}"
    })
    @Transactional
    void deveRejeitarMudancaIncompativelComRastreioExistente(String payload) throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        jdbcTemplate.update("update Venda set status = 'FINALIZADA', codigoRastreio = 'BR123456789XX' where idVenda = ?",
                vendaId);
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject("""
                select count(*) from Venda where idVenda = ? and status = 'FINALIZADA'
                and tipoVenda = 'ONLINE' and canalVendaOnline = 'WHATSAPP' and codigoRastreio = 'BR123456789XX'
                """, Integer.class, vendaId));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"tipoVenda\":\"PRESENCIAL\",\"status\":\"FINALIZADA\",\"codigoRastreio\":\"BR123456789XX\"}",
            "{\"canalVendaOnline\":\"SITE\",\"status\":\"FINALIZADA\",\"codigoRastreio\":\"BR123456789XX\"}"
    })
    @Transactional
    void deveRejeitarTipoOuCanalInvalidoMesmoFinalizando(String payload) throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isBadRequest());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject("""
                select count(*) from Venda where idVenda = ? and status = 'PENDENTE'
                and tipoVenda = 'ONLINE' and canalVendaOnline = 'WHATSAPP' and codigoRastreio is null
                """, Integer.class, vendaId));
    }

    @Test
    @Transactional
    void devePermitirMudarEstadoDepoisDeRemoverRastreio() throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        jdbcTemplate.update("update Venda set status = 'FINALIZADA', codigoRastreio = 'BR123456789XX' where idVenda = ?",
                vendaId);
        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", vendaId))
                .andExpect(status().isNoContent());
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PENDENTE\",\"canalVendaOnline\":\"SITE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.canalVendaOnline").value("SITE"))
                .andExpect(jsonPath("$.codigoRastreio").doesNotExist());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject("""
                select count(*) from Venda where idVenda = ? and status = 'PENDENTE'
                and canalVendaOnline = 'SITE' and codigoRastreio is null
                """, Integer.class, vendaId));
    }

    @Test
    @Transactional
    void deveIsolarRemocaoEAtualizacaoDeRastreioPorOrganizacao() throws Exception {
        Long vendaId = criarVendaWhatsAppParaRastreio();
        jdbcTemplate.update("insert into Organizacao (nome, limite) values ('Organizacao teste rastreio', 10)");
        Long organizacaoId = jdbcTemplate.queryForObject(
                "select idOrganizacao from Organizacao where nome = 'Organizacao teste rastreio'", Long.class);
        jdbcTemplate.update("""
                update Venda set fkOrganizacao = ?, status = 'FINALIZADA', codigoRastreio = 'BR123456789XX'
                where idVenda = ?
                """, organizacaoId, vendaId);
        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", vendaId))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"codigoRastreio\":\"OUTRO\"}"))
                .andExpect(status().isNotFound());
        entityManager.flush();
        assertEquals("BR123456789XX", jdbcTemplate.queryForObject(
                "select codigoRastreio from Venda where idVenda = ?", String.class, vendaId));
    }

    @Test
    void deveRetornar404AoRemoverRastreioDeVendaInexistente() throws Exception {
        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
    void funcionarioNaoPodeRemoverOuAtualizarRastreio() throws Exception {
        Long vendaId = criarVendaSimples("maria@email.com", TipoVenda.ONLINE, CanalVendaOnline.WHATSAPP, StatusVenda.FINALIZADA, LocalDateTime.now());
        jdbcTemplate.update("UPDATE Venda SET codigoRastreio = 'BR123456789XX' WHERE idVenda = ?", vendaId);
        String codigoAntes = "BR123456789XX";
        mockMvc.perform(delete("/vendas/{id}/codigo-rastreio", vendaId))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/vendas/{id}", vendaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"codigoRastreio\":\"OUTRO\"}"))
                .andExpect(status().isForbidden());
        assertEquals(codigoAntes, jdbcTemplate.queryForObject(
                "select codigoRastreio from Venda where idVenda = ?", String.class, vendaId));
    }

    @Test
    @WithAnonymousUser
    void deveExigirAutenticacaoParaRemoverRastreio() throws Exception {
        mockMvc.perform(delete("/vendas/1/codigo-rastreio"))
                .andExpect(status().isUnauthorized());
    }

    private Long criarVendaWhatsAppParaRastreio() throws Exception {
        mockMvc.perform(post("/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"clienteId":1,"forma":"Pix","tipoVenda":"ONLINE","canalVendaOnline":"WHATSAPP",
                             "itens":[{"produtoId":1,"quantidade":1}]}
                            """))
                .andExpect(status().isCreated());
        entityManager.flush();
        entityManager.clear();
        return jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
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

    private Long criarVendaSimples(String emailCliente, TipoVenda tipoVenda, CanalVendaOnline canal, StatusVenda status, LocalDateTime dataHora) {
        Long orgId = jdbcTemplate.queryForObject(
                "SELECT fkOrganizacao FROM Usuario WHERE email = 'admin@perfumaria.com'", Long.class);
        Long clienteId = jdbcTemplate.queryForObject(
                "SELECT idCliente FROM Cliente WHERE email = ?", Long.class, emailCliente);
        Long produtoId = jdbcTemplate.queryForObject(
                "SELECT idProduto FROM Produto WHERE nome = 'Sauvage' AND Organizacao_idOrganizacao = ? LIMIT 1", Long.class, orgId);

        jdbcTemplate.update("""
                INSERT INTO Venda (fkCliente, dataHoraVenda, valorTotal, subtotal, tipoVenda, canalVendaOnline,
                    desconto, tipoDesconto, status, fkOrganizacao)
                VALUES (?, ?, 100, 100, ?, ?, 0, 'VALOR', ?, ?)
                """, clienteId, Timestamp.valueOf(dataHora), tipoVenda.name(), canal == null ? null : canal.name(), status.name(), orgId);
        Long vendaId = jdbcTemplate.queryForObject("SELECT MAX(idVenda) FROM Venda", Long.class);
        jdbcTemplate.update("""
                INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal,
                    custoTotalSnapshot, tipoItem, valorUnitario, nomeItem)
                VALUES (?, ?, ?, 1, 100, 50, 'PRODUTO', 100, 'Sauvage')
                """, produtoId, clienteId, vendaId);
        return vendaId;
    }

    @Test
    @Transactional
    @DisplayName("deve listar vendas como página com defaults")
    void deveListarComPaginacaoPadrao() throws Exception {
        criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.now());

        mockMvc.perform(get("/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tipoVenda").exists())
                .andExpect(jsonPath("$.content[0].status").exists())
                .andExpect(jsonPath("$.content[0].tipoDesconto").exists());
    }

    @Test
    @Transactional
    @DisplayName("deve filtrar vendas online por canal")
    void deveFiltrarPorTipoECanal() throws Exception {
        criarVendaSimples("maria@email.com", TipoVenda.ONLINE, CanalVendaOnline.WHATSAPP, StatusVenda.FINALIZADA, LocalDateTime.now());
        criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.now());

        mockMvc.perform(get("/vendas")
                        .param("tipoVenda", "ONLINE")
                        .param("canalVendaOnline", "WHATSAPP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].tipoVenda").value("ONLINE"))
                .andExpect(jsonPath("$.content[0].canalVendaOnline").value("WHATSAPP"));
    }

    @Test
    @Transactional
    @DisplayName("deve filtrar vendas finalizadas")
    void deveFiltrarFinalizadas() throws Exception {
        criarVendaSimples("maria@email.com", TipoVenda.ONLINE, CanalVendaOnline.SITE, StatusVenda.PENDENTE, LocalDateTime.now());
        criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.now());

        mockMvc.perform(get("/vendas").param("vendaFinalizada", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].status").value("FINALIZADA"));
    }

    @Test
    @Transactional
    @DisplayName("deve filtrar vendas canceladas")
    void deveFiltrarCanceladas() throws Exception {
        criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.CANCELADA, LocalDateTime.now());
        criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.now());

        mockMvc.perform(get("/vendas").param("vendaCancelada", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].status").value("CANCELADA"));
    }

    @Test
    @Transactional
    @DisplayName("deve filtrar pelo nome do cliente sem diferenciar maiúsculas")
    void deveFiltrarPorNomeCliente() throws Exception {
        criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.now());
        criarVendaSimples("joao@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.now());

        mockMvc.perform(get("/vendas").param("nomeCliente", "maria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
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
    @Transactional
    void deveOrdenarVendasPeloHorarioERetornarDataHoraVendaNasRespostas() throws Exception {
        Long id1 = criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.parse("2030-01-01T18:30:00"));
        Long id2 = criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.parse("2030-01-01T09:00:00"));

        mockMvc.perform(get("/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id1))
                .andExpect(jsonPath("$.content[0].dataHoraVenda").value("2030-01-01T18:30"))
                .andExpect(jsonPath("$.content[1].id").value(id2));
        mockMvc.perform(get("/dashboard/vendas-recentes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendas[0].vendaId").value(id1))
                .andExpect(jsonPath("$.vendas[0].dataHoraVenda").value("2030-01-01T18:30"))
                .andExpect(jsonPath("$.vendas[1].vendaId").value(id2));
    }

    @Test
    @Transactional
    void vendasWhatsAppFinalizadasDevemPermitirRastreio() throws Exception {
        Long vendaId = criarVendaSimples("maria@email.com", TipoVenda.ONLINE, CanalVendaOnline.WHATSAPP, StatusVenda.FINALIZADA, LocalDateTime.now());
        jdbcTemplate.update("UPDATE Venda SET codigoRastreio = 'BR202610070BR' WHERE idVenda = ?", vendaId);

        mockMvc.perform(get("/vendas")
                        .param("canalVendaOnline", "WHATSAPP")
                        .param("vendaFinalizada", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].codigoRastreio").value("BR202610070BR"));
    }

    @Test
    @Transactional
    @DisplayName("deve paginar no banco omitindo pendentes e filtrando por busca e pagamento")
    void deveFiltrarHistoricoNoServidor() throws Exception {
        Long pix = criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.parse("2030-01-03T10:00:00"));
        Long credito = criarVendaSimples("joao@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.CANCELADA, LocalDateTime.parse("2030-01-02T10:00:00"));
        Long creditoLegado = criarVendaSimples("joao@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.parse("2030-01-01T10:00:00"));
        Long pendente = criarVendaSimples("maria@email.com", TipoVenda.ONLINE, CanalVendaOnline.SITE, StatusVenda.PENDENTE, LocalDateTime.parse("2030-01-04T10:00:00"));
        jdbcTemplate.update("UPDATE Venda SET tipo = 'Pix' WHERE idVenda IN (?, ?)", pix, pendente);
        jdbcTemplate.update("UPDATE Venda SET tipo = 'CARTAO_CREDITO' WHERE idVenda = ?", credito);
        jdbcTemplate.update("UPDATE Venda SET tipo = 'Cartao de Credito' WHERE idVenda = ?", creditoLegado);

        mockMvc.perform(get("/vendas").param("excluirPendentes", "true").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(pix))
                .andExpect(jsonPath("$.content[1].id").value(credito));

        mockMvc.perform(get("/vendas").param("excluirPendentes", "true").param("formaPagamento", "Cartão de crédito"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].id").value(credito))
                .andExpect(jsonPath("$.content[1].id").value(creditoLegado));

        mockMvc.perform(get("/vendas").param("excluirPendentes", "true").param("formaPagamento", "DINHEIRO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(get("/vendas").param("excluirPendentes", "true").param("busca", "MARIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(pix));

        mockMvc.perform(get("/vendas").param("busca", "V-" + creditoLegado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(creditoLegado));
    }

    @Test
    @Transactional
    @DisplayName("deve resumir vendas da organizacao com faturamento das finalizadas")
    void deveRetornarResumoDeVendas() throws Exception {
        Long finalizada = criarVendaSimples("maria@email.com", TipoVenda.ONLINE, CanalVendaOnline.SITE, StatusVenda.FINALIZADA, LocalDateTime.now());
        Long comDesconto = criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.FINALIZADA, LocalDateTime.now());
        criarVendaSimples("maria@email.com", TipoVenda.PRESENCIAL, null, StatusVenda.CANCELADA, LocalDateTime.now());
        criarVendaSimples("maria@email.com", TipoVenda.ONLINE, CanalVendaOnline.SITE, StatusVenda.PENDENTE, LocalDateTime.now());
        jdbcTemplate.update("UPDATE Venda SET valorFrete = 15 WHERE idVenda = ?", finalizada);
        jdbcTemplate.update("UPDATE Venda SET desconto = 10, tipoDesconto = 'PERCENTUAL' WHERE idVenda = ?", comDesconto);

        mockMvc.perform(get("/vendas/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVendas").value(4))
                .andExpect(jsonPath("$.vendasFinalizadas").value(2))
                .andExpect(jsonPath("$.vendasCanceladas").value(1))
                .andExpect(jsonPath("$.vendasPendentes").value(1))
                .andExpect(jsonPath("$.faturamentoTotal").value(closeTo(205.0, 0.001)));
    }

    @Test
    @WithMockUser(username = "funcionario@perfumaria.com", roles = "FUNCIONARIO")
    @DisplayName("funcionario nao acessa o resumo financeiro de vendas")
    void funcionarioNaoAcessaResumo() throws Exception {
        mockMvc.perform(get("/vendas/resumo")).andExpect(status().isForbidden());
    }

    @Test
    void bancoIniciaSemHistoricoDeVendas() throws Exception {
        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from Venda", Integer.class));
        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from ItensVenda", Integer.class));
    }
}