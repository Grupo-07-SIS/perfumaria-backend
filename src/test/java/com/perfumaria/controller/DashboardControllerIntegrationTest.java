package com.perfumaria.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Isolar os dados seed das escritas feitas pelos demais testes de integração.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:dashboard-test;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@WithMockUser(username = "admin@perfumaria.com", roles = "ADMIN")
class DashboardControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @Test
    void deveRetornarKpisConsolidadosSemPeriodo() throws Exception {
        mockMvc.perform(get("/dashboard/kpis"))
                .andExpect(status().isOk())
            .andExpect(jsonPath("$.vendasPeriodo.vendas").value(4))
            .andExpect(jsonPath("$.vendasPeriodo.comparacaoPeriodoAnterior").value(0.0))
            .andExpect(jsonPath("$.faturamentoPeriodo.valor").value(1899.70))
            .andExpect(jsonPath("$.faturamentoPeriodo.comparacaoAnterior").value(0.0))
                .andExpect(jsonPath("$.margemLucro.valor").value(closeTo(42.096, 0.001)))
            .andExpect(jsonPath("$.margemLucro.comparacaoAnterior").value(0.0))
            .andExpect(jsonPath("$.clientesCadastrados").value(greaterThanOrEqualTo(3)))
            .andExpect(jsonPath("$.produtosCriticos").value(2));
    }

    @Test
    void deveFiltrarPorDatasInclusivasEmFormatoIso() throws Exception {
        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-03-01")
                        .param("dataFim", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(2))
                .andExpect(jsonPath("$.vendasPeriodo.comparacaoPeriodoAnterior").value(100.0))
                .andExpect(jsonPath("$.faturamentoPeriodo.valor").value(599.90))
                .andExpect(jsonPath("$.faturamentoPeriodo.comparacaoAnterior").value(100.0))
                .andExpect(jsonPath("$.margemLucro.valor").value(closeTo(41.657, 0.001)))
                .andExpect(jsonPath("$.margemLucro.comparacaoAnterior").value(100.0))
                .andExpect(jsonPath("$.clientesCadastrados").value(3))
                .andExpect(jsonPath("$.produtosCriticos").value(2));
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
            void deveRetornarProdutosComEstoqueCriticoOrdenados() throws Exception {
            mockMvc.perform(get("/dashboard/estoque-critico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtos.length()").value(2))
                .andExpect(jsonPath("$.produtos[0].nome").value("Bleu de Chanel"))
                .andExpect(jsonPath("$.produtos[0].quantidadeDisponivel").value(8))
                .andExpect(jsonPath("$.produtos[1].nome").value("Sauvage"))
                .andExpect(jsonPath("$.produtos[1].quantidadeDisponivel").value(12));
            }

            @Test
            void deveRetornarAsSeisVendasMaisRecentes() throws Exception {
            mockMvc.perform(get("/dashboard/vendas-recentes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendas.length()").value(4))
                .andExpect(jsonPath("$.vendas[0].cliente").value("Joao Santos"))
                .andExpect(jsonPath("$.vendas[0].dataVenda").value("2026-04-10T00:00:00"))
                .andExpect(jsonPath("$.vendas[0].status").value("CANCELADA"))
                .andExpect(jsonPath("$.vendas[1].dataVenda").value("2026-04-01T00:00:00"));
            }

            @Test
            void deveDistribuirFaturamentoPorCategoriaNoPeriodo() throws Exception {
            mockMvc.perform(get("/dashboard/distribuicao-categorias")
                    .param("dataInicio", "2026-03-01")
                    .param("dataFim", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPeriodo").value(599.90))
                .andExpect(jsonPath("$.categorias.length()").value(1))
                .andExpect(jsonPath("$.categorias[0].categoria").value("Perfume"))
                .andExpect(jsonPath("$.categorias[0].valor").value(599.90));
            }

            @Test
            void deveRetornarTopCincoProdutosNoPeriodo() throws Exception {
            mockMvc.perform(get("/dashboard/top-produtos")
                    .param("dataInicio", "2026-03-01")
                    .param("dataFim", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtos.length()").value(1))
                .andExpect(jsonPath("$.produtos[0].posicao").value(1))
                .andExpect(jsonPath("$.produtos[0].nomeProduto").value("Sauvage"))
                .andExpect(jsonPath("$.produtos[0].categoria").value("Perfume"))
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
}