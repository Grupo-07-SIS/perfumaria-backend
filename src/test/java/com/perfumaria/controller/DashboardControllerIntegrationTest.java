package com.perfumaria.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.stream.Stream;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Isolar os dados seed das escritas feitas pelos demais testes de integração.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:dashboard-test;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@WithMockUser(username = "admin@perfumaria.com", roles = "ADMIN")
class DashboardControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;

    @Test
    void perfilTestNaoCarregaVendasSinteticasNemAlteraEstoqueInicial() {
        assertEquals(0L, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM Venda", Long.class));
        assertEquals(84L, jdbcTemplate.queryForObject("""
                SELECT SUM(estoqueAtual) FROM Produto
                WHERE nome IN ('Sauvage', 'Bleu de Chanel', 'Le Male',
                               'Lavanda & Ylang', 'Rosa & Baunilha', 'Flor de Laranjeira')
                """, Long.class));
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    private void inserirVendaComItem(String emailCliente, String nomeProduto, String dataHora,
                                     double valor, double custo, String status, String tipoVenda) {
        Long orgId = jdbcTemplate.queryForObject(
                "SELECT fkOrganizacao FROM Usuario WHERE email = 'admin@perfumaria.com'", Long.class);
        Long clienteId = jdbcTemplate.queryForObject(
                "SELECT idCliente FROM Cliente WHERE email = ?", Long.class, emailCliente);
        Long produtoId = jdbcTemplate.queryForObject(
                "SELECT idProduto FROM Produto WHERE nome = ? AND Organizacao_idOrganizacao = ? LIMIT 1", Long.class, nomeProduto, orgId);
        String canal = "ONLINE".equals(tipoVenda) ? "WHATSAPP" : null;

        jdbcTemplate.update("""
                INSERT INTO Venda (fkCliente, dataHoraVenda, valorTotal, subtotal, tipoVenda, canalVendaOnline,
                    desconto, tipoDesconto, status, fkOrganizacao)
                VALUES (?, ?, ?, ?, ?, ?, 0, 'VALOR', ?, ?)
                """, clienteId, Timestamp.valueOf(LocalDateTime.parse(dataHora)), valor, valor, tipoVenda, canal, status, orgId);
        Long vendaId = jdbcTemplate.queryForObject("SELECT MAX(idVenda) FROM Venda", Long.class);
        jdbcTemplate.update("""
                INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal,
                    custoTotalSnapshot, tipoItem, valorUnitario, nomeItem)
                VALUES (?, ?, ?, 1, ?, ?, 'PRODUTO', ?, ?)
                """, produtoId, clienteId, vendaId, valor, custo, valor, nomeProduto);
    }

        @Test
        @Transactional
        void deveContarVendasFinalizadasPorCanalRespeitandoPeriodoEOrganizacao() throws Exception {
                inserirVendaComItem("maria@email.com", "Sauvage", "2042-01-01T00:00:00", 100, 50, "FINALIZADA", "PRESENCIAL");
                inserirVendaComItem("maria@email.com", "Sauvage", "2042-01-01T12:00:00", 100, 50, "FINALIZADA", "ONLINE");
                inserirVendaComItem("maria@email.com", "Sauvage", "2042-01-01T23:59:59", 100, 50, "FINALIZADA", "ONLINE");
                jdbcTemplate.update("UPDATE Venda SET canalVendaOnline='SITE' WHERE idVenda=(SELECT MAX(idVenda) FROM Venda)");
                inserirVendaComItem("maria@email.com", "Sauvage", "2042-01-01T15:00:00", 100, 50, "PENDENTE", "ONLINE");
                inserirVendaComItem("maria@email.com", "Sauvage", "2042-01-01T16:00:00", 100, 50, "CANCELADA", "PRESENCIAL");
                inserirVendaComItem("maria@email.com", "Sauvage", "2042-01-02T00:00:00", 100, 50, "FINALIZADA", "PRESENCIAL");
                inserirVendaComItem("maria@email.com", "Sauvage", "2042-01-01T18:00:00", 100, 50, "FINALIZADA", "PRESENCIAL");
                jdbcTemplate.update("INSERT INTO Organizacao(nome, limite) VALUES ('Organizacao QA canal', 5)");
                Long outraOrganizacao = jdbcTemplate.queryForObject("SELECT MAX(idOrganizacao) FROM Organizacao", Long.class);
                jdbcTemplate.update("UPDATE Venda SET fkOrganizacao=? WHERE idVenda=(SELECT MAX(idVenda) FROM Venda)", outraOrganizacao);
                mockMvc.perform(get("/dashboard/vendas-por-canal").param("dataInicio", "2042-01-01").param("dataFim", "2042-01-01"))
                                .andExpect(status().isOk()).andExpect(jsonPath("$.presencial").value(1))
                                .andExpect(jsonPath("$.whatsapp").value(1)).andExpect(jsonPath("$.site").value(1));
        }

        @Test
        void deveRetornarZeroParaCanaisSemVendasERejeitarPeriodoInvertido() throws Exception {
                mockMvc.perform(get("/dashboard/vendas-por-canal").param("dataInicio", "2043-01-01").param("dataFim", "2043-01-01"))
                                .andExpect(status().isOk()).andExpect(jsonPath("$.presencial").value(0))
                                .andExpect(jsonPath("$.whatsapp").value(0)).andExpect(jsonPath("$.site").value(0));
                mockMvc.perform(get("/dashboard/vendas-por-canal").param("dataInicio", "2043-01-02").param("dataFim", "2043-01-01"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(username = "admin@perfumaria.com", roles = "FUNCIONARIO")
        void funcionarioNaoPodeConsultarVendasPorCanal() throws Exception {
                mockMvc.perform(get("/dashboard/vendas-por-canal")).andExpect(status().isForbidden());
        }

        @Test
        @org.springframework.security.test.context.support.WithAnonymousUser
        void anonimoNaoPodeConsultarVendasPorCanal() throws Exception {
                mockMvc.perform(get("/dashboard/vendas-por-canal")).andExpect(status().isUnauthorized());
        }

        @Test
        void deveRetornarKpisConsolidadosSemPeriodo() throws Exception {
        mockMvc.perform(get("/dashboard/kpis"))
                .andExpect(status().isOk())
            .andExpect(jsonPath("$.vendasPeriodo.vendas").value(0))
            .andExpect(jsonPath("$.vendasPeriodo.comparacaoPeriodoAnterior").value(0.0))
            .andExpect(jsonPath("$.faturamentoPeriodo.valor").value(0.0))
            .andExpect(jsonPath("$.faturamentoPeriodo.comparacaoAnterior").value(0.0))
                .andExpect(jsonPath("$.margemLucro.valor").value(0.0))
            .andExpect(jsonPath("$.margemLucro.comparacaoAnterior").value(0.0))
            .andExpect(jsonPath("$.ticketMedio").doesNotExist())
            .andExpect(jsonPath("$.clientesCadastrados").doesNotExist())
            .andExpect(jsonPath("$.produtosCriticos").value(quantidadeProdutosCriticos()));
    }

    @Test
    @Transactional
    void deveFiltrarPorDatasInclusivasEmFormatoIso() throws Exception {
        inserirVendaComItem("maria@email.com", "Sauvage", "2026-03-01T10:15:00", 599.90, 350.0, "FINALIZADA", "PRESENCIAL");
        inserirVendaComItem("maria@email.com", "Bleu de Chanel", "2026-03-15T18:45:00", 699.90, 400.0, "PENDENTE", "ONLINE");

        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-03-01")
                        .param("dataFim", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(2))
                .andExpect(jsonPath("$.vendasPeriodo.comparacaoPeriodoAnterior").value(100.0))
                .andExpect(jsonPath("$.faturamentoPeriodo.valor").value(599.90))
                .andExpect(jsonPath("$.ticketMedio").doesNotExist())
                .andExpect(jsonPath("$.faturamentoPeriodo.comparacaoAnterior").value(100.0))
                .andExpect(jsonPath("$.margemLucro.valor").value(closeTo(41.657, 0.001)))
                .andExpect(jsonPath("$.margemLucro.comparacaoAnterior").value(100.0))
                .andExpect(jsonPath("$.clientesCadastrados").doesNotExist())
                .andExpect(jsonPath("$.produtosCriticos").value(quantidadeProdutosCriticos()));
    }

    @Test
    void deveRejeitarDatasInvalidas() throws Exception {
        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-04-01")
                        .param("dataFim", "2026-03-31"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/dashboard/kpis").param("dataInicio", "01-03-2026"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    void deveExibirQuedaDeVendasEPeriodoComMargemNegativa() throws Exception {
        inserirVendaComItem("maria@email.com", "Sauvage", "2026-09-26T10:00:00", 300.0, 520.0, "FINALIZADA", "PRESENCIAL");
        for (int i = 1; i <= 7; i++) {
            inserirVendaComItem("maria@email.com", "Sauvage", "2026-09-27T10:00:0" + i, 100.0, 50.0, "FINALIZADA", "PRESENCIAL");
        }
        for (int i = 1; i <= 5; i++) {
            inserirVendaComItem("maria@email.com", "Sauvage", "2026-10-04T10:00:0" + i, 100.0, 50.0, "FINALIZADA", "PRESENCIAL");
        }

        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-10-03")
                        .param("dataFim", "2026-10-09"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(5))
                .andExpect(jsonPath("$.vendasPeriodo.comparacaoPeriodoAnterior").value(-37.5));

        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-09-26")
                        .param("dataFim", "2026-09-26"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(1))
                .andExpect(jsonPath("$.faturamentoPeriodo.valor").value(300.0))
                .andExpect(jsonPath("$.margemLucro.valor").value(closeTo(-73.333333, 0.001)));
    }

    @Test
    @Transactional
    void deveExibirCrescimentoDeVendasEntreSemanas() throws Exception {
        for (int i = 1; i <= 3; i++) {
            inserirVendaComItem("maria@email.com", "Sauvage", "2026-09-20T10:00:0" + i, 100.0, 50.0, "FINALIZADA", "PRESENCIAL");
        }
        for (int i = 1; i <= 8; i++) {
            inserirVendaComItem("maria@email.com", "Sauvage", "2026-09-27T10:00:0" + i, 100.0, 50.0, "FINALIZADA", "PRESENCIAL");
        }

        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-09-26")
                        .param("dataFim", "2026-10-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(8))
                .andExpect(jsonPath("$.vendasPeriodo.comparacaoPeriodoAnterior")
                        .value(closeTo(166.666667, 0.001)));
    }

            @Test
            void deveRetornarProdutosComEstoqueCriticoOrdenados() throws Exception {
            mockMvc.perform(get("/dashboard/estoque-critico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtos.length()").value(lessThanOrEqualTo(4)))
                .andExpect(jsonPath("$.produtos[0].nome").exists())
                .andExpect(jsonPath("$.produtos[0].quantidadeDisponivel").exists());
            }

            @Test
            @Transactional
            void deveRetornarAsSeisVendasMaisRecentes() throws Exception {
            for (int i = 1; i <= 6; i++) {
                String dia = String.format("%02d", i);
                inserirVendaComItem("maria@email.com", "Sauvage", "2026-10-" + dia + "T10:00:00", 100.0, 50.0, "FINALIZADA", "PRESENCIAL");
            }

            mockMvc.perform(get("/dashboard/vendas-recentes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendas.length()").value(6))
                .andExpect(jsonPath("$.vendas[0].cliente").value("Maria Silva"))
                .andExpect(jsonPath("$.vendas[0].dataHoraVenda").value("2026-10-06T10:00"))
                .andExpect(jsonPath("$.vendas[0].status").value("FINALIZADA"))
                .andExpect(jsonPath("$.vendas[1].dataHoraVenda").value("2026-10-05T10:00"));
            }

            @Test
            @Transactional
            void deveDistribuirFaturamentoPorCategoriaNoPeriodo() throws Exception {
            inserirVendaComItem("maria@email.com", "Sauvage", "2026-03-01T10:15:00", 599.90, 350.0, "FINALIZADA", "PRESENCIAL");

            mockMvc.perform(get("/dashboard/distribuicao-categorias")
                    .param("dataInicio", "2026-03-01")
                    .param("dataFim", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPeriodo").value(599.90))
                .andExpect(jsonPath("$.categorias.length()").value(1))
                .andExpect(jsonPath("$.categorias[0].categoria").value("Amadeirados"))
                .andExpect(jsonPath("$.categorias[0].valor").value(599.90));
            }

            @Test
            @Transactional
            void deveRatearDescontoEntreCategoriasSemFreteNemVendasNaoFinalizadas() throws Exception {
            Long orgId = jdbcTemplate.queryForObject(
                    "SELECT fkOrganizacao FROM Usuario WHERE email = 'admin@perfumaria.com'", Long.class);
            Long clienteId = jdbcTemplate.queryForObject(
                    "SELECT idCliente FROM Cliente WHERE email = 'maria@email.com'", Long.class);
            // Venda 1: 300 (Amadeirados) + 100 (Florais), 10% de desconto e R$ 25 de frete -> 270 + 90.
            Long vendaComDescontoPercentual = inserirVenda(clienteId, orgId, "2043-05-10T10:00:00", 400, 10, "PERCENTUAL", 25, "FINALIZADA");
            inserirItem(vendaComDescontoPercentual, clienteId, "Sauvage", 300);
            inserirItem(vendaComDescontoPercentual, clienteId, "Lavanda & Ylang", 100);
            // Venda 2: 200 (Cítricos) com R$ 50 de desconto -> 150.
            Long vendaComDescontoValor = inserirVenda(clienteId, orgId, "2043-05-11T10:00:00", 200, 50, "VALOR", 0, "FINALIZADA");
            inserirItem(vendaComDescontoValor, clienteId, "Maré Cítrica", 200);
            // Pendentes e canceladas nao entram no faturamento.
            inserirItem(inserirVenda(clienteId, orgId, "2043-05-12T10:00:00", 500, 0, "VALOR", 0, "PENDENTE"), clienteId, "Sauvage", 500);
            inserirItem(inserirVenda(clienteId, orgId, "2043-05-12T11:00:00", 700, 0, "VALOR", 0, "CANCELADA"), clienteId, "Sauvage", 700);

            mockMvc.perform(get("/dashboard/distribuicao-categorias")
                    .param("dataInicio", "2043-05-01")
                    .param("dataFim", "2043-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorias.length()").value(3))
                .andExpect(jsonPath("$.categorias[0].categoria").value("Amadeirados"))
                .andExpect(jsonPath("$.categorias[0].valor").value(270.0))
                .andExpect(jsonPath("$.categorias[1].categoria").value("Cítricos"))
                .andExpect(jsonPath("$.categorias[1].valor").value(150.0))
                .andExpect(jsonPath("$.categorias[2].categoria").value("Florais"))
                .andExpect(jsonPath("$.categorias[2].valor").value(90.0))
                .andExpect(jsonPath("$.totalPeriodo").value(510.0));
            mockMvc.perform(get("/dashboard/kpis")
                    .param("dataInicio", "2043-05-01")
                    .param("dataFim", "2043-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faturamentoPeriodo.valor").value(510.0));
            mockMvc.perform(get("/dashboard/distribuicao-tipos-produto")
                    .param("dataInicio", "2043-05-01")
                    .param("dataFim", "2043-05-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPeriodo").value(510.0));
            }

            private Long inserirVenda(Long clienteId, Long orgId, String dataHora, double subtotal, double desconto,
                                      String tipoDesconto, double frete, String status) {
            jdbcTemplate.update("""
                    INSERT INTO Venda (fkCliente, dataHoraVenda, valorTotal, subtotal, tipoVenda,
                        desconto, tipoDesconto, valorFrete, status, fkOrganizacao)
                    VALUES (?, ?, ?, ?, 'PRESENCIAL', ?, ?, ?, ?, ?)
                    """, clienteId, Timestamp.valueOf(LocalDateTime.parse(dataHora)), subtotal, subtotal,
                    desconto, tipoDesconto, frete, status, orgId);
            return jdbcTemplate.queryForObject("SELECT MAX(idVenda) FROM Venda", Long.class);
            }

            private void inserirItem(Long vendaId, Long clienteId, String nomeProduto, double precoTotal) {
            Long produtoId = jdbcTemplate.queryForObject(
                    "SELECT MIN(idProduto) FROM Produto WHERE nome = ?", Long.class, nomeProduto);
            jdbcTemplate.update("""
                    INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal,
                        custoTotalSnapshot, tipoItem, valorUnitario, nomeItem)
                    VALUES (?, ?, ?, 1, ?, 10, 'PRODUTO', ?, ?)
                    """, produtoId, clienteId, vendaId, precoTotal, precoTotal, nomeProduto);
            }

            @Test
            @Transactional
            void deveRetornarTopCincoProdutosNoPeriodo() throws Exception {
            inserirVendaComItem("maria@email.com", "Sauvage", "2026-03-01T10:15:00", 599.90, 350.0, "FINALIZADA", "PRESENCIAL");

            mockMvc.perform(get("/dashboard/top-produtos")
                    .param("dataInicio", "2026-03-01")
                    .param("dataFim", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtos.length()").value(1))
                .andExpect(jsonPath("$.produtos[0].posicao").value(1))
                .andExpect(jsonPath("$.produtos[0].nomeProduto").value("Sauvage"))
                .andExpect(jsonPath("$.produtos[0].categoria").value("Amadeirados"))
                .andExpect(jsonPath("$.produtos[0].quantidadeVendas").value(1));
            }

            @Test
            void deveRejeitarPeriodoInvertidoNosEndpointsComFiltro() throws Exception {
            mockMvc.perform(get("/dashboard/distribuicao-categorias")
                    .param("dataInicio", "2026-04-01")
                    .param("dataFim", "2026-03-31"))
                .andExpect(status().isBadRequest());

            mockMvc.perform(get("/dashboard/top-produtos")
                    .param("dataInicio", "2026-04-01")
                    .param("dataFim", "2026-03-31"))
                .andExpect(status().isBadRequest());
            }

    @Test
    @WithMockUser(username = "funcionario@perfumaria.com", roles = "FUNCIONARIO")
    void funcionarioNaoPodeAcessarDashboard() throws Exception {
        mockMvc.perform(get("/dashboard/kpis")).andExpect(status().isForbidden());
        mockMvc.perform(get("/dashboard/series-temporais")
                .param("dataInicio", "2026-10-01")
                .param("dataFim", "2026-10-02")
                .param("agrupamento", "DIA")).andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void deveUsarHorarioDosDadosDeExemploNaSerieHoraria() throws Exception {
        inserirVendaComItem("maria@email.com", "Sauvage", "2026-10-05T14:10:00", 100.0, 50.0, "FINALIZADA", "PRESENCIAL");

        mockMvc.perform(get("/dashboard/series-temporais")
                        .param("dataInicio", "2026-10-05")
                        .param("dataFim", "2026-10-05")
                        .param("agrupamento", "HORA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodos.length()").value(24))
                .andExpect(jsonPath("$.periodos[14].rotulo").value("14h"))
                .andExpect(jsonPath("$.periodos[14].vendas").value(1))
                .andExpect(jsonPath("$.periodos[14].faturamento").value(100.0));
    }

    @Test
    void deveValidarParametrosObrigatoriosEOrdenacaoNaSerieTemporal() throws Exception {
        mockMvc.perform(get("/dashboard/series-temporais")
                        .param("dataInicio", "2026-10-05")
                        .param("dataFim", "2026-10-04")
                        .param("agrupamento", "DIA"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/dashboard/series-temporais")
                        .param("dataInicio", "2026-10-05")
                        .param("dataFim", "2026-10-06")
                        .param("agrupamento", "ANO"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/dashboard/series-temporais"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    void dashboardEClientePermanecemNoEscopoDaOrganizacaoAutenticada() throws Exception {
        String suffix = Long.toString(System.nanoTime());
        jdbcTemplate.update("INSERT INTO Organizacao (nome, limite) VALUES (?, 10)", "Outra org " + suffix);
        Long outraOrg = jdbcTemplate.queryForObject(
                "SELECT idOrganizacao FROM Organizacao WHERE nome = ?", Long.class, "Outra org " + suffix);
        Long perfumeCategoria = jdbcTemplate.queryForObject(
                "SELECT idCategoria FROM Categoria WHERE nome = 'Amadeirados'", Long.class);
        jdbcTemplate.update("""
                INSERT INTO Produto (nome, marca, precoPago, precoVenda, dataCadastro, fkCategoria, status,
                    volume, medida, estoqueAtual, Organizacao_idOrganizacao)
                VALUES (?, 'Teste', 10, 20, CURRENT_DATE, ?, 1, 100, 'ML', 5, ?)
                """, "Produto isolado " + suffix, perfumeCategoria, outraOrg);
        Long produtoOutraOrg = jdbcTemplate.queryForObject(
                "SELECT idProduto FROM Produto WHERE nome = ?", Long.class, "Produto isolado " + suffix);
        jdbcTemplate.update("""
                INSERT INTO Cliente (nome, dataCadastro, telefone, email, status, fkOrganizacao)
                VALUES (?, CURRENT_DATE, ?, ?, 1, ?)
                """, "Cliente isolado", null, "isolado" + suffix + "@example.com", outraOrg);
        Long clienteId = jdbcTemplate.queryForObject(
                "SELECT idCliente FROM Cliente WHERE email = ?", Long.class, "isolado" + suffix + "@example.com");
        jdbcTemplate.update("""
                INSERT INTO Venda (fkCliente, dataHoraVenda, valorTotal, subtotal, tipoVenda, status, fkOrganizacao)
                VALUES (?, CURRENT_TIMESTAMP, 0, 0, 'PRESENCIAL', 'PENDENTE', ?)
                """, clienteId, outraOrg);

        mockMvc.perform(get("/dashboard/kpis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(0))
                .andExpect(jsonPath("$.clientesCadastrados").doesNotExist());
        mockMvc.perform(get("/clientes/" + clienteId)).andExpect(status().isNotFound());
        Long clienteDaOrgAtual = jdbcTemplate.queryForObject(
                "SELECT idCliente FROM Cliente WHERE email = 'maria@email.com'", Long.class);
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"clienteId":%d,"tipoVenda":"PRESENCIAL","itens":[{"produtoId":%d,"quantidade":1}]}
                        """.formatted(clienteId, 1L)))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/vendas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"clienteId":%d,"tipoVenda":"PRESENCIAL","itens":[{"produtoId":%d,"quantidade":1}]}
                        """.formatted(clienteDaOrgAtual, produtoOutraOrg)))
                .andExpect(status().isNotFound());
    }

    @Test
    void devePreencherDiasSemMovimentoComZero() throws Exception {
        mockMvc.perform(get("/dashboard/series-temporais")
                        .param("dataInicio", "2026-01-01")
                        .param("dataFim", "2026-01-02")
                        .param("agrupamento", "DIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodos.length()").value(2))
                .andExpect(jsonPath("$.periodos[0].vendas").value(0))
                .andExpect(jsonPath("$.periodos[1].faturamento").value(0));
    }

    @Test
    void devePreencherAgrupamentoMensalComZero() throws Exception {
        mockMvc.perform(get("/dashboard/series-temporais")
                        .param("dataInicio", "2026-01-02")
                        .param("dataFim", "2026-01-30")
                        .param("agrupamento", "MES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodos.length()").value(1))
                .andExpect(jsonPath("$.periodos[0].inicio").value("2026-01-01T00:00:00"))
                .andExpect(jsonPath("$.periodos[0].vendas").value(0))
                .andExpect(jsonPath("$.periodos[0].faturamento").value(0));
    }

    @Test
    @Transactional
    void serieHorariaContaPendentesEFinalizadasMasFaturamentoFinalizadoLiquidoSemFrete() throws Exception {
        Long orgId = jdbcTemplate.queryForObject(
                "SELECT fkOrganizacao FROM Usuario WHERE email = 'admin@perfumaria.com'", Long.class);
        Long clienteId = jdbcTemplate.queryForObject(
                "SELECT idCliente FROM Cliente WHERE email = 'maria@email.com'", Long.class);
        Long produtoId = jdbcTemplate.queryForObject("""
                SELECT p.idProduto FROM Produto p JOIN Categoria c ON c.idCategoria = p.fkCategoria
                WHERE p.nome = 'Sauvage' AND c.nome = 'Amadeirados' AND p.Organizacao_idOrganizacao = ?
                ORDER BY p.idProduto LIMIT 1
                """, Long.class, orgId);
        LocalDate dia = LocalDate.of(2026, 10, 6);
        LocalDateTime horario = dia.atTime(9, 20);
        for (String statusVenda : List.of("FINALIZADA", "PENDENTE", "CANCELADA")) {
            double valor = "PENDENTE".equals(statusVenda) ? 50.0 : 100.0;
            double desconto = "FINALIZADA".equals(statusVenda) ? 10.0 : 0.0;
            jdbcTemplate.update("""
                    INSERT INTO Venda (fkCliente, dataHoraVenda, valorTotal, subtotal, tipoVenda,
                        desconto, tipoDesconto, valorFrete, status, fkOrganizacao)
                    VALUES (?, ?, ?, ?, 'PRESENCIAL', ?, 'VALOR', 25, ?, ?)
                    """, clienteId, Timestamp.valueOf(horario), valor, valor, desconto, statusVenda, orgId);
            Long idVenda = jdbcTemplate.queryForObject("SELECT MAX(idVenda) FROM Venda", Long.class);
            jdbcTemplate.update("""
                    INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal,
                        custoTotalSnapshot, tipoItem, nomeItem)
                    VALUES (?, ?, ?, 1, ?, 10, 'PRODUTO', 'Serie teste')
                    """, produtoId, clienteId, idVenda, valor);
        }

        mockMvc.perform(get("/dashboard/series-temporais")
                        .param("dataInicio", dia.toString())
                        .param("dataFim", dia.toString())
                        .param("agrupamento", "HORA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodos[9].vendas").value(2))
                .andExpect(jsonPath("$.periodos[9].faturamento").value(90.0));
    }

    @Test
    @Transactional
    void deveIncluirDiaFinalInteiroEExcluirDiasAdjacentesEmTodosOsRelatorios() throws Exception {
        Long orgId = jdbcTemplate.queryForObject(
                "SELECT fkOrganizacao FROM Usuario WHERE email = 'admin@perfumaria.com'", Long.class);
        Long clienteId = jdbcTemplate.queryForObject(
                "SELECT idCliente FROM Cliente WHERE email = 'maria@email.com'", Long.class);
        Long produtoId = jdbcTemplate.queryForObject("""
                SELECT p.idProduto FROM Produto p JOIN Categoria c ON c.idCategoria = p.fkCategoria
                WHERE p.nome = 'Sauvage' AND c.nome = 'Amadeirados' AND p.Organizacao_idOrganizacao = ?
                ORDER BY p.idProduto LIMIT 1
                """, Long.class, orgId);
        LocalDate dia = LocalDate.of(2030, 1, 31);
        for (LocalDateTime horario : List.of(
                dia.atStartOfDay().minusNanos(1000),
                dia.atStartOfDay(),
                dia.plusDays(1).atStartOfDay().minusNanos(1000),
                dia.plusDays(1).atStartOfDay())) {
            jdbcTemplate.update("""
                    INSERT INTO Venda (fkCliente, dataHoraVenda, valorTotal, subtotal, tipoVenda,
                        desconto, tipoDesconto, status, fkOrganizacao)
                    VALUES (?, ?, 100, 100, 'PRESENCIAL', 0, 'VALOR', 'FINALIZADA', ?)
                    """, clienteId, Timestamp.valueOf(horario), orgId);
            Long vendaId = jdbcTemplate.queryForObject("SELECT MAX(idVenda) FROM Venda", Long.class);
            jdbcTemplate.update("""
                    INSERT INTO ItensVenda (fkProduto, fkCliente, fkVenda, quantidade, precoTotal,
                        custoTotalSnapshot, tipoItem, nomeItem)
                    VALUES (?, ?, ?, 1, 100, 10, 'PRODUTO', 'Limite de periodo')
                    """, produtoId, clienteId, vendaId);
        }

        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", dia.toString()).param("dataFim", dia.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(2))
                .andExpect(jsonPath("$.faturamentoPeriodo.valor").value(200.0))
                .andExpect(jsonPath("$.margemLucro.valor").value(90.0));
        mockMvc.perform(get("/dashboard/distribuicao-categorias")
                        .param("dataInicio", dia.toString()).param("dataFim", dia.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPeriodo").value(200.0));
        mockMvc.perform(get("/dashboard/top-produtos")
                        .param("dataInicio", dia.toString()).param("dataFim", dia.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtos.length()").value(1))
                .andExpect(jsonPath("$.produtos[0].quantidadeVendas").value(2));
        for (String agrupamento : List.of("DIA", "MES")) {
            mockMvc.perform(get("/dashboard/series-temporais")
                            .param("dataInicio", dia.toString()).param("dataFim", dia.toString())
                            .param("agrupamento", agrupamento))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.periodos.length()").value(1))
                    .andExpect(jsonPath("$.periodos[0].vendas").value(2))
                    .andExpect(jsonPath("$.periodos[0].faturamento").value(200.0));
        }
        mockMvc.perform(get("/dashboard/series-temporais")
                        .param("dataInicio", dia.toString()).param("dataFim", dia.toString())
                        .param("agrupamento", "HORA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodos[0].vendas").value(1))
                .andExpect(jsonPath("$.periodos[23].vendas").value(1));
    }

    @Test
    @Transactional
    void deveOmitirKpisRemovidosEmPeriodosComESemVendas() throws Exception {
        inserirVendaComItem("maria@email.com", "Sauvage", "2026-09-28T10:00:00", 200.0, 100.0, "FINALIZADA", "PRESENCIAL");
        inserirVendaComItem("maria@email.com", "Sauvage", "2026-10-04T10:00:00", 300.0, 150.0, "FINALIZADA", "PRESENCIAL");
        inserirVendaComItem("maria@email.com", "Sauvage", "2026-10-05T10:00:00", 100.0, 50.0, "PENDENTE", "ONLINE");

        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-10-03")
                        .param("dataFim", "2026-10-09"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketMedio").doesNotExist())
                .andExpect(jsonPath("$.clientesCadastrados").doesNotExist());

        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-10-05")
                        .param("dataFim", "2026-10-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketMedio").doesNotExist())
                .andExpect(jsonPath("$.clientesCadastrados").doesNotExist());

        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-01-01")
                        .param("dataFim", "2026-01-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketMedio").doesNotExist())
                .andExpect(jsonPath("$.clientesCadastrados").doesNotExist());
    }

    @Test
    void deveManterRotasEspecificasRemovidas() throws Exception {
        for (String rota : rotasRemovidas().toList()) {
            mockMvc.perform(get("/dashboard/" + rota))
                    .andExpect(status().isNotFound());
        }
    }

    private Stream<String> rotasRemovidas() {
        return Stream.of(
                "kpis-dashboard",
                "distribuicao-categoria",
                "evolucao-clientes",
                "volume-produtos",
                "produtos-parados",
                "clientes-ativos",
                "margem-lucro",
                "giro-estoque",
                "funil-vendas"
        );
    }

    private long quantidadeProdutosCriticos() {
        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM Produto
                WHERE Organizacao_idOrganizacao = (SELECT fkOrganizacao FROM Usuario WHERE email = 'admin@perfumaria.com')
                  AND estoqueAtual <= (SELECT o.limite FROM Organizacao o
                      JOIN Usuario u ON u.fkOrganizacao = o.idOrganizacao
                      WHERE u.email = 'admin@perfumaria.com')
                """,
                Long.class);
    }
}