package com.perfumaria.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
@DisplayName("VendasController - Testes de Integração")
class VendasControllerIntegrationTest {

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