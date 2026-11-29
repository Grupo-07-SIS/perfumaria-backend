package com.perfumaria.service;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:dashboard-dev-data;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("dev")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@WithMockUser(username = "admin@perfumaria.com", roles = "ADMIN")
class DashboardDevDataIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveCarregarVendasComItensCustosCanaisEEstoqueConsistentes() {
        assertEquals(42L, contar("SELECT COUNT(*) FROM Venda"));
        assertEquals(30L, contar("SELECT COUNT(*) FROM Venda WHERE status = 'FINALIZADA'"));
        assertEquals(6L, contar("SELECT COUNT(*) FROM Venda WHERE status = 'PENDENTE'"));
        assertEquals(6L, contar("SELECT COUNT(*) FROM Venda WHERE status = 'CANCELADA'"));
        assertEquals(3L, contar("SELECT COUNT(DISTINCT COALESCE(canalVendaOnline, tipoVenda)) FROM Venda"));
        assertEquals(42L, contar("""
                SELECT COUNT(*) FROM Venda v
                JOIN ItensVenda i ON i.fkVenda = v.idVenda
                JOIN Cliente c ON c.idCliente = v.fkCliente
                JOIN Produto p ON p.idProduto = i.fkProduto
                WHERE i.custoTotalSnapshot = p.precoPago
                  AND i.precoTotal = v.subtotal AND v.valorTotal = v.subtotal
                  AND i.fkCliente = v.fkCliente
                  AND c.fkOrganizacao = v.fkOrganizacao
                  AND p.Organizacao_idOrganizacao = v.fkOrganizacao
                  AND v.estoqueReservado = (v.status <> 'CANCELADA')
                """));
        assertEquals(1L, contar("SELECT COUNT(*) FROM Venda WHERE CAST(dataHoraVenda AS DATE) = CURRENT_DATE"));
        assertEquals(0L, contar("SELECT COUNT(*) FROM Produto WHERE estoqueAtual < 0"));
        assertEquals(48L, contar("""
                SELECT SUM(estoqueAtual) FROM Produto
                WHERE nome IN ('Sauvage', 'Bleu de Chanel', 'Le Male',
                               'Lavanda & Ylang', 'Rosa & Baunilha', 'Flor de Laranjeira')
                """));
    }

    @Test
    void dashboardDeveExibirIndicadoresDaCargaDev() throws Exception {
        LocalDate hoje = jdbcTemplate.queryForObject("SELECT CURRENT_DATE", LocalDate.class);
        String inicio = hoje.minusDays(6).toString();
        String fim = hoje.toString();

        mockMvc.perform(get("/dashboard/kpis").param("dataInicio", inicio).param("dataFim", fim))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(6))
                .andExpect(jsonPath("$.faturamentoPeriodo.valor", greaterThan(0.0)))
                .andExpect(jsonPath("$.margemLucro.valor", greaterThan(0.0)));
        mockMvc.perform(get("/dashboard/kpis").param("dataInicio", fim).param("dataFim", fim))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendasPeriodo.vendas").value(1))
                .andExpect(jsonPath("$.faturamentoPeriodo.valor", closeTo(539.91, 0.01)));
        mockMvc.perform(get("/dashboard/vendas-por-canal").param("dataInicio", inicio).param("dataFim", fim))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.presencial").value(2))
                .andExpect(jsonPath("$.whatsapp").value(2))
                .andExpect(jsonPath("$.site").value(1));
        mockMvc.perform(get("/dashboard/series-temporais")
                        .param("dataInicio", inicio).param("dataFim", fim).param("agrupamento", "DIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodos", hasSize(7)))
                .andExpect(jsonPath("$.periodos[6].vendas").value(1));
        mockMvc.perform(get("/dashboard/top-produtos").param("dataInicio", inicio).param("dataFim", fim))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtos", hasSize(5)));
        mockMvc.perform(get("/dashboard/distribuicao-categorias").param("dataInicio", inicio).param("dataFim", fim))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorias", hasSize(greaterThan(1))));
        String categorias = mockMvc.perform(get("/dashboard/distribuicao-categorias").param("dataInicio", inicio).param("dataFim", fim))
                .andReturn().getResponse().getContentAsString();
        double totalCategorias = ((Number) JsonPath.read(categorias, "$.totalPeriodo")).doubleValue();
        mockMvc.perform(get("/dashboard/distribuicao-tipos-produto").param("dataInicio", inicio).param("dataFim", fim))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipos", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.tipos[0].rotulo").isString())
                .andExpect(jsonPath("$.totalPeriodo", closeTo(totalCategorias, 0.01)));
        mockMvc.perform(get("/dashboard/vendas-recentes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendas", hasSize(6)));
    }

    private long contar(String sql) {
        return jdbcTemplate.queryForObject(sql, Long.class);
    }
}
