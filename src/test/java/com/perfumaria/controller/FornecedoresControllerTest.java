package com.perfumaria.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.service.FornecedorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes da camada HTTP do {@link FornecedoresController}.
 *
 * <p>Foca apenas em concerns da camada web — não duplica regra de negócio:
 * <ul>
 *   <li>Roteamento e mapeamento de status HTTP (200, 201, 204, 400, 404, 409)</li>
 *   <li>Serialização do contrato JSON (campos, tipos, content-type)</li>
 *   <li>Desserialização do request (corpo vazio, JSON malformado, tipo inválido em path/body)</li>
 *   <li>Mapeamento exceção → status</li>
 * </ul>
 * As regras de validação e negócio do service são cobertas em
 * {@code FornecedorServiceTest}.</p>
 *
 * <p><b>Nota:</b> os cenários 401 (CT-FORNECEDORES-003/004/005/008/016/017/022/028/029)
 * dependem do filtro de segurança e são exercidos no
 * {@code FornecedoresControllerIntegrationTest}, pois o standalone-MockMvc usado
 * aqui não carrega a SecurityFilterChain.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FornecedoresController - Camada HTTP")
class FornecedoresControllerTest {

    @Mock
    private FornecedorService fornecedorService;

    @InjectMocks
    private FornecedoresController fornecedoresController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(fornecedoresController).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    private FornecedorResponseDTO buildResponse(Long id, String nome, String email) {
        FornecedorResponseDTO dto = new FornecedorResponseDTO();
        dto.setId(id);
        dto.setNome(nome);
        dto.setCnpj("12345678000195");
        dto.setEmail(email);
        dto.setTelefone("11987654321");
        dto.setFkOrganizacao(1L);
        dto.setOrganizacaoNome("Perfumaria Central");
        return dto;
    }

    private FornecedorRequestDTO buildRequest(String nome, String email) {
        FornecedorRequestDTO req = new FornecedorRequestDTO();
        req.setNome(nome);
        req.setCnpj("12345678000195");
        req.setEmail(email);
        req.setTelefone("11987654321");
        req.setFkOrganizacao(1L);
        return req;
    }

    // ============================================================
    // GET /fornecedores
    // ============================================================
    @Nested
    @DisplayName("GET /fornecedores")
    class ListarFornecedores {

        @Test
        @DisplayName("CT-FORNECEDORES-001/006: 200 + contrato JSON da listagem")
        void deveSerializarListagemConformeContrato() throws Exception {
            // Arrange
            when(fornecedorService.listar(null)).thenReturn(List.of(
                    buildResponse(1L, "Natura", "contato@natura.com"),
                    buildResponse(2L, "O Boticário", "contato@boticario.com")));

            // Act + Assert
            mockMvc.perform(get("/fornecedores"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].nome").value("Natura"))
                    .andExpect(jsonPath("$[0].telefone").value("11987654321"))
                    .andExpect(jsonPath("$[0].numero").doesNotExist())
                    .andExpect(jsonPath("$[0].email").value("contato@natura.com"))
                    .andExpect(jsonPath("$[0].fkOrganizacao").value(1))
                    .andExpect(jsonPath("$[0].organizacaoNome").value("Perfumaria Central"));
        }

        @Test
        @DisplayName("deve encaminhar o nome para busca")
        void deveEncaminharNomeParaBusca() throws Exception {
            when(fornecedorService.listar("Natura")).thenReturn(List.of());

            mockMvc.perform(get("/fornecedores").param("nome", "Natura"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());

            verify(fornecedorService).listar("Natura");
        }
    }

    // ============================================================
    // GET /fornecedores/{id}
    // ============================================================
    @Nested
    @DisplayName("GET /fornecedores/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("CT-FORNECEDORES-014/019: 200 + contrato JSON do fornecedor")
        void deveSerializarFornecedor() throws Exception {
            // Arrange
            when(fornecedorService.buscarPorId(10L))
                    .thenReturn(buildResponse(10L, "Natura", "contato@natura.com"));

            // Act + Assert
            mockMvc.perform(get("/fornecedores/{id}", 10L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.nome").value("Natura"))
                    .andExpect(jsonPath("$.email").value("contato@natura.com"));
        }

        @Test
        @DisplayName("CT-FORNECEDORES-015: RecursoNaoEncontradoException → 404")
        void deveMapearNaoEncontradoPara404() throws Exception {
            // Arrange
            when(fornecedorService.buscarPorId(999L))
                    .thenThrow(new RecursoNaoEncontradoException("Fornecedor não encontrado"));

            // Act + Assert
            mockMvc.perform(get("/fornecedores/{id}", 999L))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-018: 400 quando ID na URL não é numérico")
        void deveRetornar400QuandoIdNaoNumerico() throws Exception {
            // Act + Assert
            mockMvc.perform(get("/fornecedores/{id}", "id-invalido"))
                    .andExpect(status().isBadRequest());

            verify(fornecedorService, never()).buscarPorId(any());
        }
    }

    // ============================================================
    // POST /fornecedores
    // ============================================================
    @Nested
    @DisplayName("POST /fornecedores")
    class CriarFornecedor {

        @Test
        @DisplayName("CT-FORNECEDORES-007/013: 201 + contrato JSON do fornecedor criado")
        void deveRetornar201ESerializarFornecedor() throws Exception {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com");
            when(fornecedorService.criar(any(FornecedorRequestDTO.class)))
                    .thenReturn(buildResponse(42L, "Natura", "contato@natura.com"));

            // Act + Assert
            mockMvc.perform(post("/fornecedores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(42))
                    .andExpect(jsonPath("$.nome").value("Natura"))
                    .andExpect(jsonPath("$.email").value("contato@natura.com"))
                    .andExpect(jsonPath("$.fkOrganizacao").value(1));
        }

                @Test
                @DisplayName("deve aceitar criação sem fkOrganizacao no JSON")
                void deveAceitarCriacaoSemFkOrganizacao() throws Exception {
                    FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com");
                    req.setFkOrganizacao(null);
                    when(fornecedorService.criar(any(FornecedorRequestDTO.class)))
                        .thenReturn(buildResponse(42L, "Natura", "contato@natura.com"));

                    mockMvc.perform(post("/fornecedores")
                            .principal(() -> "admin@perfumaria.com")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                        .andExpect(status().isCreated());

                    verify(fornecedorService).criar(any(FornecedorRequestDTO.class));
                }

        @Test
        @DisplayName("CT-FORNECEDORES-009: 400 quando o corpo está vazio")
        void deveRetornar400QuandoCorpoVazio() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/fornecedores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verify(fornecedorService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-010: Bean Validation rejeita campos obrigatórios ausentes com 400")
        void deveMapearCamposObrigatoriosAusentesPara400() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/fornecedores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());

            verify(fornecedorService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-011: 400 quando tipo de dado é inválido (fkOrganizacao como string)")
        void deveRetornar400QuandoTipoDeDadoInvalido() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/fornecedores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\":\"Natura\",\"email\":\"a@b.com\",\"fkOrganizacao\":\"abc\"}"))
                    .andExpect(status().isBadRequest());

            verify(fornecedorService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-012: 400 quando JSON está malformado (parse error)")
        void deveRetornar400QuandoJsonMalformado() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/fornecedores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\": \"Natura\","))
                    .andExpect(status().isBadRequest());

            verify(fornecedorService, never()).criar(any());
        }

        @Test
        @DisplayName("EmailDuplicadoException → 409")
        void deveMapearEmailDuplicadoPara409() throws Exception {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com");
            when(fornecedorService.criar(any(FornecedorRequestDTO.class)))
                    .thenThrow(new EmailDuplicadoException("Email já cadastrado"));

            // Act + Assert
            mockMvc.perform(post("/fornecedores")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isConflict());
        }
    }

    // ============================================================
    // PUT /fornecedores/{id}
    // ============================================================
    @Nested
    @DisplayName("PUT /fornecedores/{id}")
    class AtualizarFornecedor {

        @Test
        @DisplayName("CT-FORNECEDORES-020/025: 200 + contrato JSON do fornecedor atualizado")
        void deveRetornar200ESerializarAtualizado() throws Exception {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura Cosmética", "novo@natura.com");
            when(fornecedorService.atualizar(eq(5L), any(FornecedorRequestDTO.class)))
                    .thenReturn(buildResponse(5L, "Natura Cosmética", "novo@natura.com"));

            // Act + Assert
            mockMvc.perform(put("/fornecedores/{id}", 5L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(5))
                    .andExpect(jsonPath("$.nome").value("Natura Cosmética"));
        }

                @Test
                @DisplayName("deve aceitar atualização sem fkOrganizacao no JSON")
                void deveAceitarAtualizacaoSemFkOrganizacao() throws Exception {
                    FornecedorRequestDTO req = buildRequest("Natura Cosmética", "novo@natura.com");
                    req.setFkOrganizacao(null);
                    when(fornecedorService.atualizar(eq(5L), any(FornecedorRequestDTO.class)))
                        .thenReturn(buildResponse(5L, "Natura Cosmética", "novo@natura.com"));

                    mockMvc.perform(put("/fornecedores/{id}", 5L)
                            .principal(() -> "admin@perfumaria.com")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                        .andExpect(status().isOk());

                    verify(fornecedorService).atualizar(eq(5L), any(FornecedorRequestDTO.class));
                }

        @Test
        @DisplayName("CT-FORNECEDORES-021: RecursoNaoEncontradoException → 404")
        void deveMapearNaoEncontradoPara404() throws Exception {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com");
            when(fornecedorService.atualizar(eq(999L), any(FornecedorRequestDTO.class)))
                    .thenThrow(new RecursoNaoEncontradoException("Fornecedor não encontrado"));

            // Act + Assert
            mockMvc.perform(put("/fornecedores/{id}", 999L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-023: 400 quando ID na URL não é numérico")
        void deveRetornar400QuandoIdNaoNumerico() throws Exception {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com");

            // Act + Assert
            mockMvc.perform(put("/fornecedores/{id}", "id-invalido")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());

            verify(fornecedorService, never()).atualizar(any(), any());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-024: 400 quando JSON está malformado")
        void deveRetornar400QuandoJsonMalformado() throws Exception {
            // Act + Assert
            mockMvc.perform(put("/fornecedores/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\": "))
                    .andExpect(status().isBadRequest());
        }
    }

    // ============================================================
    // DELETE /fornecedores/{id}
    // ============================================================
    @Nested
    @DisplayName("DELETE /fornecedores/{id}")
    class RemoverFornecedor {

        @Test
        @DisplayName("CT-FORNECEDORES-026: 204 sem corpo na resposta")
        void deveRetornar204SemCorpo() throws Exception {
            // Arrange
            doNothing().when(fornecedorService).remover(7L);

            // Act + Assert
            mockMvc.perform(delete("/fornecedores/{id}", 7L))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));
        }

        @Test
        @DisplayName("CT-FORNECEDORES-027: RecursoNaoEncontradoException → 404")
        void deveMapearNaoEncontradoPara404() throws Exception {
            // Arrange
            doThrow(new RecursoNaoEncontradoException("Fornecedor não encontrado"))
                    .when(fornecedorService).remover(999L);

            // Act + Assert
            mockMvc.perform(delete("/fornecedores/{id}", 999L))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-FORNECEDORES-030: 400 quando ID na URL não é numérico")
        void deveRetornar400QuandoIdNaoNumerico() throws Exception {
            // Act + Assert
            mockMvc.perform(delete("/fornecedores/{id}", "id-invalido"))
                    .andExpect(status().isBadRequest());

            verify(fornecedorService, never()).remover(any());
        }
    }
}
