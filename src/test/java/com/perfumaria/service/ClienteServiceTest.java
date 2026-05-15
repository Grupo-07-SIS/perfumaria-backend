package com.perfumaria.service;

import com.perfumaria.dto.cliente.ClienteRequestDTO;
import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.exception.TelefoneDuplicadoException;
import com.perfumaria.model.Cliente;
import com.perfumaria.model.Endereco;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.VendaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários puros do {@link ClienteService}.
 *
 * <p>Mocka {@link ClienteRepository} e {@link VendaRepository}. Não passa por MockMvc nem
 * pela camada HTTP — valida apenas regras de negócio: validação de campos obrigatórios,
 * verificação de telefone duplicado, soft delete, mapeamento de DTOs e cálculo de
 * totalPedidos. Padrão AAA + classes aninhadas por método público.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService - Testes Unitários")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private VendaRepository vendaRepository;

    @InjectMocks
    private ClienteService clienteService;

    // ---------- Helpers ----------
    private Cliente buildClienteEntity(Long id, String nome, String telefone) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(id);
        cliente.setNome(nome);
        cliente.setTelefone(telefone);
        cliente.setStatus(1);
        cliente.setDataCadastro(LocalDate.now());
        return cliente;
    }

    private ClienteRequestDTO buildClienteRequest(String nome, String telefone) {
        ClienteRequestDTO request = new ClienteRequestDTO();
        request.setNome(nome);
        request.setTelefone(telefone);
        return request;
    }

    private ClienteRequestDTO buildClienteRequestComEndereco(String nome, String telefone) {
        ClienteRequestDTO request = buildClienteRequest(nome, telefone);
        EnderecoRequestDTO endereco = new EnderecoRequestDTO();
        endereco.setLogradouro("Rua das Flores");
        endereco.setNumero("123");
        endereco.setComplemento("Apto 42");
        endereco.setCep("01234-567");
        endereco.setBairro("Centro");
        endereco.setCidade("Sao Paulo");
        endereco.setUf("SP");
        request.setEndereco(endereco);
        return request;
    }

    // ============================================================
    // listar()
    // ============================================================
    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("deve retornar lista mapeada com totalPedidos por cliente")
        void deveRetornarListaMapeada() {
            // Arrange
            Cliente c1 = buildClienteEntity(1L, "Maria", "11999998888");
            Cliente c2 = buildClienteEntity(2L, "Joao", "11988887777");
            when(clienteRepository.findAll()).thenReturn(List.of(c1, c2));
            when(vendaRepository.countByClienteIdCliente(1L)).thenReturn(3);
            when(vendaRepository.countByClienteIdCliente(2L)).thenReturn(0);

            // Act
            List<ClienteResponseDTO> resultado = clienteService.listar();

            // Assert
            assertEquals(2, resultado.size());
            assertAll(
                    () -> assertEquals(1L, resultado.get(0).getId()),
                    () -> assertEquals("Maria", resultado.get(0).getNome()),
                    () -> assertEquals(3, resultado.get(0).getTotalPedidos()),
                    () -> assertEquals(0, resultado.get(1).getTotalPedidos())
            );
            verify(clienteRepository).findAll();
            verify(vendaRepository).countByClienteIdCliente(1L);
            verify(vendaRepository).countByClienteIdCliente(2L);
        }

        @Test
        @DisplayName("deve retornar lista vazia quando repositório está vazio")
        void deveRetornarListaVazia() {
            // Arrange
            when(clienteRepository.findAll()).thenReturn(Collections.emptyList());

            // Act
            List<ClienteResponseDTO> resultado = clienteService.listar();

            // Assert
            assertEquals(0, resultado.size());
            verify(vendaRepository, never()).countByClienteIdCliente(anyLong());
        }
    }

    // ============================================================
    // criar()
    // ============================================================
    @Nested
    @DisplayName("criar()")
    class Criar {

        @Test
        @DisplayName("deve criar cliente, definir status=1 e dataCadastro=hoje")
        void deveCriarClienteValido() {
            // Arrange
            ClienteRequestDTO request = buildClienteRequestComEndereco("Ana", "11977776666");
            when(clienteRepository.existsByTelefone("11977776666")).thenReturn(false);
            when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
                Cliente c = invocation.getArgument(0);
                c.setIdCliente(10L);
                return c;
            });
            when(vendaRepository.countByClienteIdCliente(10L)).thenReturn(0);

            // Act
            ClienteResponseDTO response = clienteService.criar(request);

            // Assert
            ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
            verify(clienteRepository).save(captor.capture());
            Cliente salvo = captor.getValue();
            assertAll(
                    () -> assertEquals("Ana", salvo.getNome()),
                    () -> assertEquals("11977776666", salvo.getTelefone()),
                    () -> assertEquals(1, salvo.getStatus()),
                    () -> assertEquals(LocalDate.now(), salvo.getDataCadastro()),
                    () -> assertNotNull(salvo.getEndereco())
            );
            assertEquals(10L, response.getId());
            assertEquals(0, response.getTotalPedidos());
        }

        @Test
        @DisplayName("deve lançar TelefoneDuplicadoException quando telefone já cadastrado")
        void deveLancarQuandoTelefoneDuplicado() {
            // Arrange
            ClienteRequestDTO request = buildClienteRequest("Ana", "11999998888");
            when(clienteRepository.existsByTelefone("11999998888")).thenReturn(true);

            // Act + Assert
            assertThrows(TelefoneDuplicadoException.class, () -> clienteService.criar(request));
            verify(clienteRepository, never()).save(any());
        }

        static Stream<Arguments> requestsInvalidos() {
            return Stream.of(
                    Arguments.of("request null", null),
                    Arguments.of("sem nome", buildSemNome()),
                    Arguments.of("sem telefone", buildSemTelefone())
            );
        }

        private static ClienteRequestDTO buildSemNome() {
            ClienteRequestDTO r = new ClienteRequestDTO();
            r.setTelefone("11999998888");
            return r;
        }

        private static ClienteRequestDTO buildSemTelefone() {
            ClienteRequestDTO r = new ClienteRequestDTO();
            r.setNome("Ana");
            return r;
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("requestsInvalidos")
        @DisplayName("deve lançar DadosInvalidosException para request inválido")
        void deveLancarParaRequestInvalido(String descricao, ClienteRequestDTO request) {
            // Act + Assert
            assertThrows(DadosInvalidosException.class, () -> clienteService.criar(request));
            verify(clienteRepository, never()).existsByTelefone(any());
            verify(clienteRepository, never()).save(any());
        }
    }

    // ============================================================
    // atualizar()
    // ============================================================
    @Nested
    @DisplayName("atualizar()")
    class Atualizar {

        @Test
        @DisplayName("deve atualizar nome, telefone e endereço de cliente existente")
        void deveAtualizarClienteExistente() {
            // Arrange
            Cliente existente = buildClienteEntity(1L, "Maria", "11999998888");
            existente.setEndereco(new Endereco());
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(clienteRepository.existsByTelefoneAndIdClienteNot("11900001111", 1L)).thenReturn(false);
            when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
            when(vendaRepository.countByClienteIdCliente(1L)).thenReturn(5);

            ClienteRequestDTO request = buildClienteRequestComEndereco("Maria Atualizada", "11900001111");

            // Act
            ClienteResponseDTO response = clienteService.atualizar(1L, request);

            // Assert
            assertAll(
                    () -> assertEquals("Maria Atualizada", existente.getNome()),
                    () -> assertEquals("11900001111", existente.getTelefone()),
                    () -> assertEquals(5, response.getTotalPedidos())
            );
            verify(clienteRepository).save(existente);
        }

        @Test
        @DisplayName("deve permitir atualizar mantendo o mesmo telefone (não conta como duplicado)")
        void devePermitirManterMesmoTelefone() {
            // Arrange
            Cliente existente = buildClienteEntity(1L, "Maria", "11999998888");
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(clienteRepository.existsByTelefoneAndIdClienteNot("11999998888", 1L)).thenReturn(false);
            when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

            ClienteRequestDTO request = buildClienteRequest("Maria Nova", "11999998888");

            // Act
            clienteService.atualizar(1L, request);

            // Assert
            assertEquals("Maria Nova", existente.getNome());
            verify(clienteRepository).save(existente);
        }

        @Test
        @DisplayName("deve setar endereço como null quando request envia endereço null")
        void deveLimparEnderecoQuandoRequestSemEndereco() {
            // Arrange
            Cliente existente = buildClienteEntity(1L, "Maria", "11999998888");
            existente.setEndereco(new Endereco());
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(clienteRepository.existsByTelefoneAndIdClienteNot(any(), eq(1L))).thenReturn(false);
            when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

            ClienteRequestDTO request = buildClienteRequest("Maria", "11999998888");

            // Act
            clienteService.atualizar(1L, request);

            // Assert
            assertNull(existente.getEndereco());
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando cliente não existe")
        void deveLancarQuandoClienteNaoExiste() {
            // Arrange
            when(clienteRepository.findById(999L)).thenReturn(Optional.empty());
            ClienteRequestDTO request = buildClienteRequest("Maria", "11999990000");

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> clienteService.atualizar(999L, request));
            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar TelefoneDuplicadoException quando telefone pertence a outro cliente")
        void deveLancarQuandoTelefonePertenceAOutroCliente() {
            // Arrange
            Cliente existente = buildClienteEntity(1L, "Maria", "11999998888");
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(clienteRepository.existsByTelefoneAndIdClienteNot("11900002222", 1L)).thenReturn(true);
            ClienteRequestDTO request = buildClienteRequest("Maria", "11900002222");

            // Act + Assert
            assertThrows(TelefoneDuplicadoException.class, () -> clienteService.atualizar(1L, request));
            verify(clienteRepository, never()).save(any());
        }

        static Stream<Arguments> requestsInvalidosUpdate() {
            ClienteRequestDTO semNome = new ClienteRequestDTO();
            semNome.setTelefone("11999998888");
            ClienteRequestDTO semTelefone = new ClienteRequestDTO();
            semTelefone.setNome("Maria");
            return Stream.of(
                    Arguments.of("request null", null),
                    Arguments.of("sem nome", semNome),
                    Arguments.of("sem telefone", semTelefone)
            );
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("requestsInvalidosUpdate")
        @DisplayName("deve lançar DadosInvalidosException para request inválido na atualização")
        void deveLancarParaRequestInvalido(String descricao, ClienteRequestDTO request) {
            // Act + Assert
            assertThrows(DadosInvalidosException.class, () -> clienteService.atualizar(1L, request));
            verify(clienteRepository, never()).findById(any());
            verify(clienteRepository, never()).save(any());
        }
    }

    // ============================================================
    // buscarPorNome()
    // ============================================================
    @Nested
    @DisplayName("buscarPorNome()")
    class BuscarPorNome {

        @Test
        @DisplayName("deve retornar clientes mapeados pelo termo informado")
        void deveRetornarClientesPorTermo() {
            // Arrange
            Cliente c = buildClienteEntity(1L, "Ana Oliveira", "11977776666");
            when(clienteRepository.findByNomeContainingIgnoreCase("ana")).thenReturn(List.of(c));
            when(vendaRepository.countByClienteIdCliente(1L)).thenReturn(2);

            // Act
            List<ClienteResponseDTO> resultado = clienteService.buscarPorNome("ana");

            // Assert
            assertEquals(1, resultado.size());
            assertEquals("Ana Oliveira", resultado.get(0).getNome());
            assertEquals(2, resultado.get(0).getTotalPedidos());
        }

        @Test
        @DisplayName("deve aplicar trim no termo informado antes de consultar")
        void deveAplicarTrimNoTermo() {
            // Arrange
            when(clienteRepository.findByNomeContainingIgnoreCase("ana")).thenReturn(Collections.emptyList());

            // Act
            clienteService.buscarPorNome("  ana  ");

            // Assert
            verify(clienteRepository).findByNomeContainingIgnoreCase("ana");
        }

        @Test
        @DisplayName("deve retornar lista vazia quando nada corresponde")
        void deveRetornarListaVazia() {
            // Arrange
            when(clienteRepository.findByNomeContainingIgnoreCase("xyz")).thenReturn(Collections.emptyList());

            // Act + Assert
            assertEquals(0, clienteService.buscarPorNome("xyz").size());
        }

        static Stream<Arguments> termosInvalidos() {
            return Stream.of(
                    Arguments.of("null", (String) null),
                    Arguments.of("vazio", ""),
                    Arguments.of("apenas espaços", "   ")
            );
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("termosInvalidos")
        @DisplayName("deve lançar DadosInvalidosException para termo inválido")
        void deveLancarParaTermoInvalido(String descricao, String termo) {
            // Act + Assert
            assertThrows(DadosInvalidosException.class, () -> clienteService.buscarPorNome(termo));
            verify(clienteRepository, never()).findByNomeContainingIgnoreCase(any());
        }
    }

    // ============================================================
    // remover()
    // ============================================================
    @Nested
    @DisplayName("remover()")
    class Remover {

        @Test
        @DisplayName("deve fazer soft delete (status=0) preservando o registro")
        void deveFazerSoftDelete() {
            // Arrange
            Cliente existente = buildClienteEntity(1L, "Maria", "11999998888");
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));

            // Act
            clienteService.remover(1L);

            // Assert
            assertEquals(0, existente.getStatus());
            verify(clienteRepository, times(1)).save(existente);
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando cliente não existe")
        void deveLancarQuandoClienteNaoExiste() {
            // Arrange
            when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> clienteService.remover(999L));
            verify(clienteRepository, never()).save(any());
        }
    }
}
