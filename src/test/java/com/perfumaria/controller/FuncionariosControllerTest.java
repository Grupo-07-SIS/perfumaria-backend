package com.perfumaria.controller;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioResponseDTO;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.service.FuncionarioService;

/**
 * Testes da camada HTTP do {@link FuncionariosController}.
 *
 * <p>Foca apenas em concerns da camada web — não duplica regra de negócio:
 * <ul>
 *   <li>Roteamento e mapeamento de status HTTP (200, 201, 204, 400, 404, 409)</li>
 *   <li>Serialização do contrato JSON (campos, tipos, content-type)</li>
 *   <li>Desserialização do request (corpo vazio, JSON malformado, tipo inválido em path/body)</li>
 *   <li>Mapeamento exceção → status</li>
 * </ul>
 * As regras de validação e negócio do service são cobertas em
 * {@code FuncionarioServiceTest}.</p>
 *
 * <p><b>Nota:</b> os cenários 401 (CT-FUNCIONARIOS-003/004/005/008/018/019/024/033/034)
 * dependem do filtro de segurança e são exercidos no
 * {@code FuncionariosControllerIntegrationTest}, pois o standalone-MockMvc usado
 * aqui não carrega a SecurityFilterChain.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FuncionariosController - Camada HTTP")
class FuncionariosControllerTest {

    @Mock
    private FuncionarioService funcionarioService;

    @InjectMocks
    private FuncionariosController funcionariosController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(funcionariosController).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    private FuncionarioResponseDTO buildResponse(UUID id, String nome, String email) {
        FuncionarioResponseDTO dto = new FuncionarioResponseDTO();
        dto.setId(id);
        dto.setNome(nome);
        dto.setEmail(email);
        dto.setFkTipoUsuario(2L);
        dto.setTipoUsuarioNome("Vendedor");
        return dto;
    }

    private FuncionarioRequestDTO buildRequest(String nome, String email) {
        FuncionarioRequestDTO req = new FuncionarioRequestDTO();
        req.setNome(nome);
        req.setEmail(email);
        req.setSenha("SenhaForte12!");
        req.setFkTipoUsuario(2L);
        req.setFkOrganizacao(1L);
        return req;
    }

    // ============================================================
    // GET /funcionarios
    // ============================================================
    @Nested
    @DisplayName("GET /funcionarios")
    class ListarFuncionarios {

        @Test
        @DisplayName("CT-FUNCIONARIOS-001/006: 200 + contrato JSON da listagem")
        void deveSerializarListagemConformeContrato() throws Exception {
            // Arrange
            UUID id1 = UUID.randomUUID();
            when(funcionarioService.listar(null)).thenReturn(List.of(
                    buildResponse(id1, "Admin", "admin@perfumaria.com"),
                    buildResponse(UUID.randomUUID(), "Carlos", "carlos@perfumaria.com")));

            // Act + Assert
            mockMvc.perform(get("/funcionarios"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(id1.toString()))
                    .andExpect(jsonPath("$[0].nome").value("Admin"))
                    .andExpect(jsonPath("$[0].email").value("admin@perfumaria.com"))
                    .andExpect(jsonPath("$[0].fkTipoUsuario").value(2))
                    .andExpect(jsonPath("$[0].tipoUsuarioNome").value("Vendedor"));
        }

        @Test
        @DisplayName("deve encaminhar o nome para busca")
        void deveEncaminharNomeParaBusca() throws Exception {
            when(funcionarioService.listar("Carlos")).thenReturn(List.of());

            mockMvc.perform(get("/funcionarios").param("nome", "Carlos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());

            verify(funcionarioService).listar("Carlos");
        }
    }

    // ============================================================
    // GET /funcionarios/{id}
    // ============================================================
    @Nested
    @DisplayName("GET /funcionarios/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("CT-FUNCIONARIOS-016/021: 200 + contrato JSON do funcionário")
        void deveSerializarFuncionario() throws Exception {
            // Arrange
            UUID id = UUID.randomUUID();
            when(funcionarioService.buscarPorId(id))
                    .thenReturn(buildResponse(id, "Ana", "ana@perfumaria.com"));

            // Act + Assert
            mockMvc.perform(get("/funcionarios/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString()))
                    .andExpect(jsonPath("$.nome").value("Ana"))
                    .andExpect(jsonPath("$.email").value("ana@perfumaria.com"));
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-017: RecursoNaoEncontradoException → 404")
        void deveMapearNaoEncontradoPara404() throws Exception {
            // Arrange
            UUID id = UUID.randomUUID();
            when(funcionarioService.buscarPorId(id))
                    .thenThrow(new RecursoNaoEncontradoException("Funcionário não encontrado"));

            // Act + Assert
            mockMvc.perform(get("/funcionarios/{id}", id))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-020: 400 quando ID na URL não é UUID válido")
        void deveRetornar400QuandoIdNaoEUuid() throws Exception {
            // Act + Assert
            mockMvc.perform(get("/funcionarios/{id}", "id-invalido"))
                    .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).buscarPorId(any());
        }
    }

    // ============================================================
    // POST /funcionarios
    // ============================================================
    @Nested
    @DisplayName("POST /funcionarios")
    class CriarFuncionario {

        @ParameterizedTest
        @ValueSource(strings = {"nome", "email", "fkTipoUsuario"})
        void deveValidarCamposDoGrupoDefaultNaCriacao(String campo) throws Exception {
            ObjectNode payload = objectMapper.valueToTree(buildRequest("Carlos", "carlos@perfumaria.com"));
            payload.remove(campo);

            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-007/015: 201 + contrato JSON do funcionário criado")
        void deveRetornar201ESerializarFuncionario() throws Exception {
            // Arrange
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com");
            UUID novoId = UUID.randomUUID();
            when(funcionarioService.criar(any(FuncionarioRequestDTO.class)))
                    .thenReturn(buildResponse(novoId, "Carlos", "carlos@perfumaria.com"));

            // Act + Assert
            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(novoId.toString()))
                    .andExpect(jsonPath("$.nome").value("Carlos"))
                    .andExpect(jsonPath("$.email").value("carlos@perfumaria.com"))
                    .andExpect(jsonPath("$.fkTipoUsuario").value(2));
        }

                @Test
                @DisplayName("deve aceitar criação sem fkOrganizacao no JSON")
                void deveAceitarCriacaoSemFkOrganizacao() throws Exception {
                    ObjectNode payload = objectMapper.valueToTree(buildRequest("Carlos", "carlos@perfumaria.com"));
                    payload.remove("fkOrganizacao");
                    when(funcionarioService.criar(any(FuncionarioRequestDTO.class)))
                        .thenReturn(buildResponse(UUID.randomUUID(), "Carlos", "carlos@perfumaria.com"));

                    mockMvc.perform(post("/funcionarios")
                            .principal(() -> "admin@perfumaria.com")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                        .andExpect(status().isCreated());

                    verify(funcionarioService).criar(any(FuncionarioRequestDTO.class));
                }

                @Test
                @DisplayName("deve continuar exigindo senha na criação")
                void deveRejeitarCriacaoSemSenha() throws Exception {
                    FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com");
                    req.setSenha(null);

                    mockMvc.perform(post("/funcionarios")
                            .principal(() -> "admin@perfumaria.com")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                        .andExpect(status().isBadRequest());

                    verify(funcionarioService, never()).criar(any());
                }

        @Test
        @DisplayName("CT-FUNCIONARIOS-009: 400 quando o corpo está vazio (HTTP message not readable)")
        void deveRetornar400QuandoCorpoVazio() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-014: 400 quando JSON está malformado (parse error)")
        void deveRetornar400QuandoJsonMalformado() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\": \"Carlos\","))
                    .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-013: 400 quando tipo de dado é inválido (fkTipoUsuario como string)")
        void deveRetornar400QuandoTipoDeDadoInvalido() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\":\"Carlos\",\"email\":\"a@b.com\"," +
                                    "\"senha\":\"x\",\"fkTipoUsuario\":\"abc\",\"fkOrganizacao\":1}"))
                    .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-013: EmailDuplicadoException → 409")
        void deveMapearEmailDuplicadoPara409() throws Exception {
            // Arrange
            FuncionarioRequestDTO req = buildRequest("Carlos", "admin@perfumaria.com");
            when(funcionarioService.criar(any(FuncionarioRequestDTO.class)))
                    .thenThrow(new EmailDuplicadoException("Email já cadastrado"));

            // Act + Assert
            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-011/012: RecursoNaoEncontradoException (FK inválida) → 404")
        void deveMapearFkInvalidoPara404() throws Exception {
            // Arrange
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com");
            when(funcionarioService.criar(any(FuncionarioRequestDTO.class)))
                    .thenThrow(new RecursoNaoEncontradoException("Tipo de usuário não encontrado"));

            // Act + Assert
            // Observação: o CSV (CT-011/012) prevê 400, mas a implementação atual do service
            // resolve as FKs via findById e lança RecursoNaoEncontradoException → 404.
            mockMvc.perform(post("/funcionarios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }
    }

    // ============================================================
    // PUT /funcionarios/{id}
    // ============================================================
    @Nested
    @DisplayName("PUT /funcionarios/{id}")
    class AtualizarFuncionario {

        @Test
        void deveAceitarAtualizacaoOmitindoSenhaEOrganizacao() throws Exception {
            UUID id = UUID.randomUUID();
            when(funcionarioService.atualizar(eq(id), any(FuncionarioRequestDTO.class)))
                .thenReturn(buildResponse(id, "Carlos Novo", "carlos@perfumaria.com"));

            mockMvc.perform(put("/funcionarios/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"nome":"Carlos Novo","email":"carlos@perfumaria.com","fkTipoUsuario":2}
                        """))
                .andExpect(status().isOk());

            verify(funcionarioService).atualizar(eq(id), any(FuncionarioRequestDTO.class));
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 5, 101})
        void deveRejeitarSenhaComTamanhoInvalido(int tamanho) throws Exception {
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com");
            req.setSenha("s".repeat(tamanho));

            mockMvc.perform(put("/funcionarios/{id}", UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).atualizar(any(), any());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-022/030: 200 + contrato JSON do funcionário atualizado")
        void deveRetornar200ESerializarAtualizado() throws Exception {
            // Arrange
            UUID id = UUID.randomUUID();
            FuncionarioRequestDTO req = buildRequest("Carlos Novo", "carlos@perfumaria.com");
            when(funcionarioService.atualizar(eq(id), any(FuncionarioRequestDTO.class)))
                    .thenReturn(buildResponse(id, "Carlos Novo", "carlos@perfumaria.com"));

            // Act + Assert
            mockMvc.perform(put("/funcionarios/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString()))
                    .andExpect(jsonPath("$.nome").value("Carlos Novo"));
        }

                @Test
                @DisplayName("deve aceitar atualização sem fkOrganizacao no JSON")
                void deveAceitarAtualizacaoSemFkOrganizacao() throws Exception {
                    UUID id = UUID.randomUUID();
                    FuncionarioRequestDTO req = buildRequest("Carlos Novo", "carlos@perfumaria.com");
                    req.setFkOrganizacao(null);
                    when(funcionarioService.atualizar(eq(id), any(FuncionarioRequestDTO.class)))
                        .thenReturn(buildResponse(id, "Carlos Novo", "carlos@perfumaria.com"));

                    mockMvc.perform(put("/funcionarios/{id}", id)
                            .principal(() -> "admin@perfumaria.com")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                        .andExpect(status().isOk());

                    verify(funcionarioService).atualizar(eq(id), any(FuncionarioRequestDTO.class));
                }

                @Test
                @DisplayName("deve aceitar atualização sem senha no JSON")
                void deveAceitarAtualizacaoSemSenha() throws Exception {
                    UUID id = UUID.randomUUID();
                    FuncionarioRequestDTO req = buildRequest("Carlos Novo", "carlos@perfumaria.com");
                    req.setSenha(null);
                    when(funcionarioService.atualizar(eq(id), any(FuncionarioRequestDTO.class)))
                        .thenReturn(buildResponse(id, "Carlos Novo", "carlos@perfumaria.com"));

                    mockMvc.perform(put("/funcionarios/{id}", id)
                            .principal(() -> "admin@perfumaria.com")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                        .andExpect(status().isOk());

                    verify(funcionarioService).atualizar(eq(id), any(FuncionarioRequestDTO.class));
                }

        @Test
        @DisplayName("CT-FUNCIONARIOS-023: RecursoNaoEncontradoException → 404")
        void deveMapearNaoEncontradoPara404() throws Exception {
            // Arrange
            UUID id = UUID.randomUUID();
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com");
            when(funcionarioService.atualizar(eq(id), any(FuncionarioRequestDTO.class)))
                    .thenThrow(new RecursoNaoEncontradoException("Funcionário não encontrado"));

            // Act + Assert
            mockMvc.perform(put("/funcionarios/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-025: 400 quando o corpo está vazio")
        void deveRetornar400QuandoCorpoVazio() throws Exception {
            // Act + Assert
            mockMvc.perform(put("/funcionarios/{id}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).atualizar(any(), any());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-027: 400 quando ID na URL não é UUID válido")
        void deveRetornar400QuandoIdNaoEUuid() throws Exception {
            // Arrange
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com");

            // Act + Assert
            mockMvc.perform(put("/funcionarios/{id}", "id-invalido")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).atualizar(any(), any());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-028: 400 quando JSON está malformado")
        void deveRetornar400QuandoJsonMalformado() throws Exception {
            // Act + Assert
            mockMvc.perform(put("/funcionarios/{id}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\": "))
                    .andExpect(status().isBadRequest());
        }
    }

    // ============================================================
    // DELETE /funcionarios/{id}
    // ============================================================
    @Nested
    @DisplayName("DELETE /funcionarios/{id}")
    class RemoverFuncionario {

        @Test
        @DisplayName("CT-FUNCIONARIOS-031: 204 sem corpo na resposta")
        void deveRetornar204SemCorpo() throws Exception {
            // Arrange
            UUID id = UUID.randomUUID();
            doNothing().when(funcionarioService).remover(id);

            // Act + Assert
            mockMvc.perform(delete("/funcionarios/{id}", id))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-032: RecursoNaoEncontradoException → 404")
        void deveMapearNaoEncontradoPara404() throws Exception {
            // Arrange
            UUID id = UUID.randomUUID();
            doThrow(new RecursoNaoEncontradoException("Funcionário não encontrado"))
                    .when(funcionarioService).remover(id);

            // Act + Assert
            mockMvc.perform(delete("/funcionarios/{id}", id))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-FUNCIONARIOS-035: 400 quando ID na URL não é UUID válido")
        void deveRetornar400QuandoIdNaoEUuid() throws Exception {
            // Act + Assert
            mockMvc.perform(delete("/funcionarios/{id}", "id-invalido"))
                    .andExpect(status().isBadRequest());

            verify(funcionarioService, never()).remover(any());
        }
    }
}
