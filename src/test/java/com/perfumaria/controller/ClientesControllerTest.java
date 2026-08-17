package com.perfumaria.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.cliente.ClienteRequestDTO;
import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.exception.TelefoneDuplicadoException;
import com.perfumaria.service.ClienteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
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
 * Testes da camada HTTP do {@link ClientesController}.
 *
 * <p>Foca apenas em concerns da camada web — não duplica regra de negócio:
 * <ul>
 *   <li>Roteamento e mapeamento de status HTTP (200, 201, 204, 400, 404, 409)</li>
 *   <li>Serialização do contrato JSON (campos, tipos, content-type)</li>
 *   <li>Desserialização do request (corpo vazio, JSON malformado, tipo inválido em path)</li>
 *   <li>Mapeamento exceção → status</li>
 * </ul>
 * As regras de validação e negócio do service são cobertas em
 * {@code ClienteServiceTest}.</p>
 *
 * <p><b>Nota:</b> {@code /clientes/**} está em {@code SecurityConfiguracao.URLS_PERMITIDAS}
 * (marcado "//temporario"), portanto cenários 401 (CT-CLIENTES-003/004/005/008/021/022/026/035/036)
 * não são aplicáveis na configuração atual.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ClientesController - Camada HTTP")
class ClientesControllerTest {

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClientesController clientesController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(clientesController).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }

    private ClienteResponseDTO buildClienteResponse(Long id, String nome, String telefone) {
        ClienteResponseDTO dto = new ClienteResponseDTO();
        dto.setId(id);
        dto.setNome(nome);
        dto.setTelefone(telefone);
        dto.setEmail(nome.toLowerCase().replace(" ", ".") + "@email.com");
        dto.setStatus(1);
        dto.setTotalPedidos(0);
        dto.setDataCadastro(LocalDate.now());

        EnderecoResponseDTO endereco = new EnderecoResponseDTO();
        endereco.setId(1L);
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setComplemento("Apto 42");
        endereco.setCep("01234-567");
        endereco.setBairro("Centro");
        endereco.setCidade("Sao Paulo");
        endereco.setUf("SP");
        dto.setEndereco(endereco);

        return dto;
    }

    private ClienteRequestDTO buildClienteRequest(String nome, String telefone) {
        ClienteRequestDTO request = new ClienteRequestDTO();
        request.setNome(nome);
        request.setTelefone(telefone);
        request.setEmail(nome.toLowerCase().replace(" ", ".") + "@email.com");

        EnderecoRequestDTO endereco = new EnderecoRequestDTO();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setCep("01234-567");
        endereco.setBairro("Centro");
        endereco.setCidade("Sao Paulo");
        endereco.setUf("SP");
        request.setEndereco(endereco);

        return request;
    }

    // ============================================================
    // GET /clientes
    // ============================================================
    @Nested
    @DisplayName("GET /clientes")
    class ListarClientes {

        @Test
        @DisplayName("CT-CLIENTES-001/006: 200 + contrato JSON da listagem")
        void deveSerializarListagemConformeContrato() throws Exception {
            // Arrange
                List<ClienteResponseDTO> clientes = new ArrayList<>();
                clientes.add(buildClienteResponse(1L, "Maria Silva", "11999998888"));
                clientes.add(buildClienteResponse(2L, "Joao Santos", "11988887777"));
                when(clienteService.listar(anyInt(), anyInt(), any(), any(), any()))
                    .thenReturn(new PageImpl<>(clientes, PageRequest.of(0, 20), clientes.size()));

            // Act + Assert
            mockMvc.perform(get("/clientes"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.content[0].id").value(1))
                    .andExpect(jsonPath("$.content[0].nome").value("Maria Silva"))
                    .andExpect(jsonPath("$.content[0].telefone").value("11999998888"))
                    .andExpect(jsonPath("$.content[0].status").value(1))
                    .andExpect(jsonPath("$.content[0].endereco.cep").value("01234-567"))
                    .andExpect(jsonPath("$.content[0].endereco.cidade").value("Sao Paulo"));
        }
    }

    // ============================================================
    // POST /clientes
    // ============================================================
    @Nested
    @DisplayName("POST /clientes")
    class CriarCliente {

        @Test
        @DisplayName("CT-CLIENTES-007/015: 201 + contrato JSON do cliente criado")
        void deveRetornar201ESerializarCliente() throws Exception {
            // Arrange
            ClienteRequestDTO request = buildClienteRequest("Ana Oliveira", "11977776666");
            when(clienteService.criar(any(ClienteRequestDTO.class)))
                    .thenReturn(buildClienteResponse(10L, "Ana Oliveira", "11977776666"));

            // Act + Assert
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.nome").value("Ana Oliveira"))
                    .andExpect(jsonPath("$.telefone").value("11977776666"))
                    .andExpect(jsonPath("$.status").value(1))
                    .andExpect(jsonPath("$.endereco.cep").value("01234-567"));
        }

        @Test
        @DisplayName("CT-CLIENTES-009: 400 quando o corpo está vazio (HTTP message not readable)")
        void deveRetornar400QuandoCorpoVazio() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verify(clienteService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-CLIENTES-014: 400 quando JSON está malformado (parse error)")
        void deveRetornar400QuandoJsonMalformado() throws Exception {
            // Act + Assert
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\": \"Ana\", "))
                    .andExpect(status().isBadRequest());

            verify(clienteService, never()).criar(any());
        }

        @Test
        @DisplayName("CT-CLIENTES-013: TelefoneDuplicadoException → 409")
        void deveMapearTelefoneDuplicadoPara409() throws Exception {
            // Arrange
            ClienteRequestDTO request = buildClienteRequest("Ana", "11999998888");
            when(clienteService.criar(any(ClienteRequestDTO.class)))
                    .thenThrow(new TelefoneDuplicadoException("Telefone do cliente ja cadastrado"));

            // Act + Assert
            mockMvc.perform(post("/clientes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict());
        }
    }

    // ============================================================
    // GET /clientes/busca
    // ============================================================
    @Nested
    @DisplayName("GET /clientes/busca")
    class BuscarClientes {

        @Test
        @DisplayName("CT-CLIENTES-016/017/023: 200 + serializa resultado")
        void deveSerializarResultadoDaBusca() throws Exception {
            // Arrange
            when(clienteService.buscarPorNome("ana"))
                    .thenReturn(List.of(buildClienteResponse(3L, "Ana Oliveira", "11977776666")));

            // Act + Assert
            mockMvc.perform(get("/clientes/busca").param("nome", "ana"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].nome").value("Ana Oliveira"));
        }

        @Test
        @DisplayName("CT-CLIENTES-019: 400 quando parâmetro 'nome' está ausente")
        void deveRetornar400QuandoParametroAusente() throws Exception {
            // Act + Assert
            mockMvc.perform(get("/clientes/busca"))
                    .andExpect(status().isBadRequest());

            verify(clienteService, never()).buscarPorNome(any());
        }
    }

    // ============================================================
    // PUT /clientes/{id}
    // ============================================================
    @Nested
    @DisplayName("PUT /clientes/{id}")
    class AtualizarCliente {

        @Test
        @DisplayName("CT-CLIENTES-024/032: 200 + contrato JSON do cliente atualizado")
        void deveRetornar200ESerializarClienteAtualizado() throws Exception {
            // Arrange
            ClienteRequestDTO request = buildClienteRequest("Maria Silva Atualizada", "11999998888");
            when(clienteService.atualizar(eq(1L), any(ClienteRequestDTO.class)))
                    .thenReturn(buildClienteResponse(1L, "Maria Silva Atualizada", "11999998888"));

            // Act + Assert
            mockMvc.perform(put("/clientes/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.nome").value("Maria Silva Atualizada"));
        }

        @Test
        @DisplayName("CT-CLIENTES-025: RecursoNaoEncontradoException → 404")
        void deveMapearNaoEncontradoPara404() throws Exception {
            // Arrange
            ClienteRequestDTO request = buildClienteRequest("Maria", "11999990000");
            when(clienteService.atualizar(eq(999L), any(ClienteRequestDTO.class)))
                    .thenThrow(new RecursoNaoEncontradoException("Cliente nao encontrado"));

            // Act + Assert
            mockMvc.perform(put("/clientes/{id}", 999L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-CLIENTES-027: 400 quando o corpo está vazio")
        void deveRetornar400QuandoCorpoVazio() throws Exception {
            // Act + Assert
            mockMvc.perform(put("/clientes/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verify(clienteService, never()).atualizar(any(), any());
        }

        @Test
        @DisplayName("CT-CLIENTES-029: 400 quando ID na URL não é numérico")
        void deveRetornar400QuandoIdNaoNumerico() throws Exception {
            // Arrange
            ClienteRequestDTO request = buildClienteRequest("Maria", "11999990000");

            // Act + Assert
            mockMvc.perform(put("/clientes/{id}", "abc")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());

            verify(clienteService, never()).atualizar(any(), any());
        }

        @Test
        @DisplayName("CT-CLIENTES-030: 400 quando JSON está malformado")
        void deveRetornar400QuandoJsonMalformado() throws Exception {
            // Act + Assert
            mockMvc.perform(put("/clientes/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\": "))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("CT-CLIENTES-031: 400 quando endereço vem com tipo inválido (string)")
        void deveRetornar400QuandoEnderecoComTipoInvalido() throws Exception {
            // Act + Assert
            mockMvc.perform(put("/clientes/{id}", 1L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\":\"Maria\",\"telefone\":\"11999998888\",\"endereco\":\"texto\"}"))
                    .andExpect(status().isBadRequest());

            verify(clienteService, never()).atualizar(any(), any());
        }
    }

    // ============================================================
    // DELETE /clientes/{id}
    // ============================================================
    @Nested
    @DisplayName("DELETE /clientes/{id}")
    class RemoverCliente {

        @Test
        @DisplayName("CT-CLIENTES-033: 204 sem corpo na resposta")
        void deveRetornar204SemCorpo() throws Exception {
            // Arrange
            doNothing().when(clienteService).remover(1L);

            // Act + Assert
            mockMvc.perform(delete("/clientes/{id}", 1L))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));
        }

        @Test
        @DisplayName("CT-CLIENTES-034: RecursoNaoEncontradoException → 404")
        void deveMapearNaoEncontradoPara404() throws Exception {
            // Arrange
            doThrow(new RecursoNaoEncontradoException("Cliente nao encontrado"))
                    .when(clienteService).remover(999L);

            // Act + Assert
            mockMvc.perform(delete("/clientes/{id}", 999L))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("CT-CLIENTES-037: 400 quando ID na URL não é numérico")
        void deveRetornar400QuandoIdNaoNumerico() throws Exception {
            // Act + Assert
            mockMvc.perform(delete("/clientes/{id}", "abc"))
                    .andExpect(status().isBadRequest());

            verify(clienteService, never()).remover(any());
        }
    }
}
