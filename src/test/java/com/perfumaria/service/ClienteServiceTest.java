package com.perfumaria.service;

import com.perfumaria.dto.cliente.ClienteRequestDTO;
import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.EmailDuplicadoException;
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
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
        cliente.setEmail("cliente" + id + "@example.com");
        cliente.setStatus(1);
        cliente.setDataCadastro(LocalDate.now());
        return cliente;
    }

    private ClienteRequestDTO buildClienteRequest(String nome, String telefone) {
        ClienteRequestDTO request = new ClienteRequestDTO();
        request.setNome(nome);
        request.setTelefone(telefone);
        request.setEmail("cliente@example.com");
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
    // listar(page, size, status, nome)
    // ============================================================
    @Nested
    @DisplayName("listar(page, size, status, nome)")
    class Listar {

        @Test
        @DisplayName("deve retornar pagina mapeada com totalPedidos")
        void deveRetornarPaginaMapeada() {
            Cliente cliente = buildClienteEntity(1L, "Maria", "11999998888");
            when(clienteRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(cliente)));
            when(vendaRepository.countByClienteIdCliente(1L)).thenReturn(3);

            Page<ClienteResponseDTO> resultado = clienteService.listar(0, 20, 1, " maria ");

            assertAll(
                    () -> assertEquals(1, resultado.getTotalElements()),
                    () -> assertEquals("Maria", resultado.getContent().get(0).getNome()),
                    () -> assertEquals(3, resultado.getContent().get(0).getTotalPedidos())
            );
            verify(clienteRepository).findAll(any(Specification.class), any(Pageable.class));
        }

        @Test
        @DisplayName("deve retornar pagina vazia sem nome informado")
        void deveRetornarPaginaVaziaSemNome() {
            when(clienteRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(Page.empty());

            Page<ClienteResponseDTO> resultado = clienteService.listar(0, 20, null, null);

            assertEquals(0, resultado.getTotalElements());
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
                    () -> assertEquals("cliente@example.com", salvo.getEmail()),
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

        @Test
        @DisplayName("deve normalizar email e rejeitar duplicidade")
        void deveLancarQuandoEmailDuplicadoNormalizado() {
            ClienteRequestDTO request = buildClienteRequest("Ana", "11900001111");
            request.setEmail("  ANA@EMAIL.COM  ");
            when(clienteRepository.existsByEmail("ana@email.com")).thenReturn(true);

            assertThrows(EmailDuplicadoException.class, () -> clienteService.criar(request));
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
        @DisplayName("deve criar novo endereço quando cliente não tem endereço e request tem endereço")
        void deveCriarEnderecoQuandoClienteSemEndereco() {
            // Arrange
            Cliente existente = buildClienteEntity(1L, "Maria", "11999998888");
            // existente.getEndereco() is null by default
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(clienteRepository.existsByTelefoneAndIdClienteNot("11999998888", 1L)).thenReturn(false);
            when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));
            when(vendaRepository.countByClienteIdCliente(1L)).thenReturn(0);

            ClienteRequestDTO request = buildClienteRequestComEndereco("Maria", "11999998888");

            // Act
            clienteService.atualizar(1L, request);

            // Assert
            assertNotNull(existente.getEndereco());
            assertEquals("Rua das Flores", existente.getEndereco().getLogradouro());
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
    }

    @Nested
    @DisplayName("reativar()")
    class Reativar {

        @ParameterizedTest
        @ValueSource(ints = {0, 1})
        void deveAtivarClientePreservandoDados(Integer statusInicial) {
            Cliente existente = buildClienteEntity(1L, "Maria", "11999998888");
            existente.setStatus(statusInicial);
            LocalDate dataCadastro = LocalDate.of(2025, 1, 15);
            existente.setDataCadastro(dataCadastro);
            Endereco endereco = new Endereco();
            endereco.setLogradouro("Rua das Flores");
            existente.setEndereco(endereco);
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(clienteRepository.save(existente)).thenReturn(existente);
            when(vendaRepository.countByClienteIdCliente(1L)).thenReturn(5);

            ClienteResponseDTO response = clienteService.reativar(1L);

            assertAll(
                    () -> assertEquals(1, existente.getStatus()),
                    () -> assertEquals(1, response.getStatus()),
                    () -> assertEquals(1L, response.getId()),
                    () -> assertEquals("Maria", response.getNome()),
                    () -> assertEquals("11999998888", response.getTelefone()),
                    () -> assertEquals("cliente1@example.com", response.getEmail()),
                    () -> assertEquals(dataCadastro, existente.getDataCadastro()),
                    () -> assertSame(endereco, existente.getEndereco()),
                    () -> assertEquals("Rua das Flores", response.getEndereco().getLogradouro()),
                    () -> assertEquals(5, response.getTotalPedidos())
            );
            verify(clienteRepository).save(existente);
            verify(clienteRepository, never()).deleteById(any());
        }

        @Test
        void deveRejeitarClienteInexistenteSemSalvar() {
            when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class, () -> clienteService.reativar(999L));

            verify(clienteRepository, never()).save(any());
            verify(vendaRepository, never()).countByClienteIdCliente(anyLong());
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
