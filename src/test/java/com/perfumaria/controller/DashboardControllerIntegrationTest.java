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

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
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
                .andExpect(jsonPath("$.faturamentoTotal").value(1899.70))
                .andExpect(jsonPath("$.totalVendas").value(4))
                .andExpect(jsonPath("$.ticketMedio").value(949.85))
                .andExpect(jsonPath("$.totalProdutos").value(greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.totalClientes").value(greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$.estoqueCritico").value(greaterThanOrEqualTo(0)))
                .andExpect(jsonPath("$.vendasPorStatus.PENDENTE").value(1))
                .andExpect(jsonPath("$.vendasPorStatus.FINALIZADA").value(2))
                .andExpect(jsonPath("$.vendasPorStatus.CANCELADA").value(1));
    }

    @Test
    void deveFiltrarPorDatasInclusivasEmFormatoIso() throws Exception {
        mockMvc.perform(get("/dashboard/kpis")
                        .param("dataInicio", "2026-03-01")
                        .param("dataFim", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faturamentoTotal").value(599.90))
                .andExpect(jsonPath("$.totalVendas").value(2))
                .andExpect(jsonPath("$.vendasPorStatus.PENDENTE").value(1))
                .andExpect(jsonPath("$.vendasPorStatus.FINALIZADA").value(1))
                .andExpect(jsonPath("$.vendasPorStatus.CANCELADA").value(0));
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
    void deveManterRotasEspecificasRemovidas() throws Exception {
        for (String rota : rotasRemovidas().toList()) {
            mockMvc.perform(get("/dashboard/" + rota))
                    .andExpect(status().isNotFound());
        }
    }

    private Stream<String> rotasRemovidas() {
        return Stream.of(
                "kpis-dashboard",
                "top-produtos",
                "distribuicao-categoria",
                "evolucao-clientes",
                "volume-produtos",
                "estoque-critico",
                "produtos-parados",
                "clientes-ativos",
                "margem-lucro",
                "giro-estoque",
                "funil-vendas"
        );
    }
}