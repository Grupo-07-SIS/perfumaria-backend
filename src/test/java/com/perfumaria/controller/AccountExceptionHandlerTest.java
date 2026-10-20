package com.perfumaria.controller;

import com.perfumaria.exception.TelefoneDuplicadoException;
import com.perfumaria.service.FornecedorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountExceptionHandlerTest {
    private FornecedorService service;
    private MockMvc mvc;
    private static final String VALID = """
            {"nome":"Fornecedor", "cnpj":"12345678000195", "email":"teste@example.com", "telefone":"11999990000"}
            """;

    @BeforeEach
    void setup() {
        service = mock(FornecedorService.class);
        FornecedoresController controller = new FornecedoresController();
        ReflectionTestUtils.setField(controller, "fornecedorService", service);
        mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new AccountExceptionHandler()).build();
    }

    @Test
    void retornaValidacaoPorCampo() throws Exception {
        mvc.perform(post("/fornecedores").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.nome").exists());
        verifyNoInteractions(service);
    }

    @Test
    void retornaTelefoneDuplicadoComoConflito() throws Exception {
        when(service.criar(any())).thenThrow(new TelefoneDuplicadoException("detalhe interno"));
        mvc.perform(post("/fornecedores").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.fields.telefone").exists());
    }

    @Test
    void traduzConflitoConcorrenteSemExporSql() throws Exception {
        when(service.criar(any())).thenThrow(new DataIntegrityViolationException("SQL secreto",
                new java.sql.SQLException("SQL secreto", "23505")));
        mvc.perform(post("/fornecedores").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("Já existe um cadastro com esses dados. Confira e-mail e telefone."))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void ocultaDetalhesDeFalhaInterna() throws Exception {
        when(service.criar(any())).thenThrow(new IllegalStateException("detalhe secreto"));
        mvc.perform(post("/fornecedores").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("O servidor está temporariamente indisponível. Tente novamente em instantes."));
    }
}