package com.perfumaria.service;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.TelefoneDuplicadoException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.model.Endereco;
import com.perfumaria.model.Fornecedor;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.FornecedorRepository;
import com.perfumaria.repository.OrganizacaoRepository;
import com.perfumaria.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.util.ReflectionTestUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários puros do {@link FornecedorService}.
 *
 * <p>Mocka {@link FornecedorRepository} e {@link OrganizacaoRepository}. Não
 * passa por MockMvc nem pela camada HTTP — valida apenas regras de negócio:
 * verificação de email duplicado, resolução de FK de organização e remoção
 * física. Padrão AAA + classes aninhadas por método público.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FornecedorService - Testes Unitários")
class FornecedorServiceTest {

    @Mock
    private FornecedorRepository fornecedorRepository;

    @Mock
    private OrganizacaoRepository organizacaoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private FornecedorService fornecedorService;

    @BeforeEach
    void configurarOrganizacaoAutenticada() {
        ReflectionTestUtils.setField(fornecedorService, "organizacaoAutenticadaService",
                new OrganizacaoAutenticadaService(usuarioRepository));
    }

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    // ---------- Helpers ----------
    private Organizacao buildOrganizacao(Long id) {
        Organizacao org = new Organizacao();
        org.setIdOrganizacao(id);
        org.setNome("Perfumaria Central");
        return org;
    }

    private Fornecedor buildFornecedor(Long id, String nome, String email) {
        Fornecedor f = new Fornecedor();
        f.setIdFornecedor(id);
        f.setNome(nome);
        f.setCnpj("12345678000195");
        f.setEmail(email);
        f.setTelefone("11987654321");
        f.setOrganizacao(buildOrganizacao(1L));
        return f;
    }

    private FornecedorRequestDTO buildRequest(String nome, String email, Long fkOrg) {
        FornecedorRequestDTO req = new FornecedorRequestDTO();
        req.setNome(nome);
        req.setCnpj("12345678000195");
        req.setEmail(email);
        req.setTelefone("11987654321");
        req.setFkOrganizacao(fkOrg);
        return req;
    }

    private EnderecoRequestDTO buildEnderecoRequest() {
        EnderecoRequestDTO end = new EnderecoRequestDTO();
        end.setLogradouro("Rua das Flores");
        end.setNumero("123");
        end.setComplemento("Sala 1");
        end.setCep("01234-567");
        end.setBairro("Centro");
        end.setCidade("Sao Paulo");
        end.setUf("SP");
        return end;
    }

    // ============================================================
    // listar()
    // ============================================================
    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("deve retornar lista mapeada para FornecedorResponseDTO")
        void deveRetornarListaMapeada() {
            // Arrange
            Fornecedor f1 = buildFornecedor(1L, "Natura", "contato@natura.com");
            Fornecedor f2 = buildFornecedor(2L, "O Boticário", "contato@boticario.com");
            when(fornecedorRepository.findAll()).thenReturn(List.of(f1, f2));

            // Act
            List<FornecedorResponseDTO> resultado = fornecedorService.listar(null);

            // Assert
            assertEquals(2, resultado.size());
            assertAll(
                    () -> assertEquals("Natura", resultado.get(0).getNome()),
                    () -> assertEquals("contato@natura.com", resultado.get(0).getEmail()),
                    () -> assertEquals("Perfumaria Central", resultado.get(0).getOrganizacaoNome()),
                    () -> assertEquals(1L, resultado.get(0).getFkOrganizacao())
            );
            verify(fornecedorRepository).findAll();
        }

        @Test
        @DisplayName("lista somente fornecedores da organização autenticada")
        void filtraFornecedoresPorOrganizacao() {
            Fornecedor daOrganizacao = buildFornecedor(1L, "Natura", "natura@email.com");
            Fornecedor deOutraOrganizacao = buildFornecedor(2L, "Concorrente", "outro@email.com");
            deOutraOrganizacao.setOrganizacao(buildOrganizacao(2L));
            Usuario autenticado = new Usuario();
            autenticado.setEmail("admin@test.com");
            autenticado.setOrganizacao(buildOrganizacao(1L));
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("admin@test.com", null, Collections.emptyList()));
            when(usuarioRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(autenticado));
            when(fornecedorRepository.findAll()).thenReturn(List.of(daOrganizacao, deOutraOrganizacao));

            List<FornecedorResponseDTO> resultado = fornecedorService.listar(null);

            assertEquals(1, resultado.size());
            assertEquals("Natura", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("deve retornar lista vazia quando repositório está vazio")
        void deveRetornarListaVazia() {
            // Arrange
            when(fornecedorRepository.findAll()).thenReturn(Collections.emptyList());

            // Act + Assert
            assertEquals(0, fornecedorService.listar(null).size());
        }

        @Test
        @DisplayName("deve buscar por trecho do nome ignorando maiusculas e minusculas")
        void deveBuscarPorNome() {
            Fornecedor fornecedor = buildFornecedor(1L, "Natura", "contato@natura.com");
            when(fornecedorRepository.findAllByNomeContainingIgnoreCase("atu"))
                    .thenReturn(List.of(fornecedor));

            List<FornecedorResponseDTO> resultado = fornecedorService.listar("  atu  ");

            assertEquals(1, resultado.size());
            assertEquals("Natura", resultado.get(0).getNome());
            verify(fornecedorRepository).findAllByNomeContainingIgnoreCase("atu");
            verify(fornecedorRepository, never()).findAll();
        }

        @Test
        @DisplayName("deve listar todos quando nome estiver vazio")
        void deveListarTodosQuandoNomeVazio() {
            when(fornecedorRepository.findAll()).thenReturn(Collections.emptyList());

            fornecedorService.listar("   ");

            verify(fornecedorRepository).findAll();
            verify(fornecedorRepository, never()).findAllByNomeContainingIgnoreCase(any());
        }
    }

    // ============================================================
    // buscarPorId()
    // ============================================================
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("deve retornar fornecedor mapeado quando ID existe")
        void deveRetornarFornecedorExistente() {
            // Arrange
            Fornecedor f = buildFornecedor(10L, "Natura", "contato@natura.com");
            when(fornecedorRepository.findById(10L)).thenReturn(Optional.of(f));

            // Act
            FornecedorResponseDTO resp = fornecedorService.buscarPorId(10L);

            // Assert
            assertAll(
                    () -> assertEquals(10L, resp.getId()),
                    () -> assertEquals("Natura", resp.getNome()),
                    () -> assertEquals("contato@natura.com", resp.getEmail())
            );
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando ID não existe")
        void deveLancarQuandoNaoEncontrado() {
            // Arrange
            when(fornecedorRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> fornecedorService.buscarPorId(999L));
        }

        @Test
        @DisplayName("deve ocultar fornecedor de outra organização")
        void deveOcultarOutraOrganizacao() {
            Fornecedor deOutraOrganizacao = buildFornecedor(12L, "Outro", "outro@email.com");
            deOutraOrganizacao.setOrganizacao(buildOrganizacao(2L));
            autenticarUsuario("admin@perfumaria.com", buildOrganizacao(1L));
            when(fornecedorRepository.findById(12L)).thenReturn(Optional.of(deOutraOrganizacao));

            assertThrows(RecursoNaoEncontradoException.class, () -> fornecedorService.buscarPorId(12L));
        }
    }

    // ============================================================
    // criar()
    // ============================================================
    @Nested
    @DisplayName("criar()")
    class Criar {

        @Test
        void rejeitaTelefoneDuplicadoNormalizado() {
            FornecedorRequestDTO request = buildRequest("Natura", " CONTATO@NATURA.COM ", 1L);
            request.setTelefone("(11) 98765-4321");
            when(fornecedorRepository.existsByTelefone("11987654321")).thenReturn(true);
            assertEquals("contato@natura.com", request.getEmail());
            assertThrows(TelefoneDuplicadoException.class, () -> fornecedorService.criar(request));
            verify(fornecedorRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve criar fornecedor com dados válidos")
        void deveCriarFornecedorValido() {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com", 1L);
            when(fornecedorRepository.existsByEmail("contato@natura.com")).thenReturn(false);
            when(fornecedorRepository.existsByCnpj("12345678000195")).thenReturn(false);
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(buildOrganizacao(1L)));
            when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(inv -> {
                Fornecedor f = inv.getArgument(0);
                f.setIdFornecedor(42L);
                return f;
            });

            // Act
            FornecedorResponseDTO resp = fornecedorService.criar(req);

            // Assert
            ArgumentCaptor<Fornecedor> captor = ArgumentCaptor.forClass(Fornecedor.class);
            verify(fornecedorRepository).save(captor.capture());
            Fornecedor salvo = captor.getValue();
            assertAll(
                    () -> assertEquals("Natura", salvo.getNome()),
                    () -> assertEquals("12345678000195", salvo.getCnpj()),
                    () -> assertEquals("contato@natura.com", salvo.getEmail()),
                    () -> assertEquals("11987654321", salvo.getTelefone()),
                    () -> assertNotNull(salvo.getOrganizacao())
            );
            assertEquals(42L, resp.getId());
        }

        @Test
        @DisplayName("deve ignorar fkOrganizacao do frontend e usar organização do usuário autenticado")
        void deveIgnorarOrganizacaoDoFrontend() {
            Organizacao organizacaoAutenticada = buildOrganizacao(7L);
            autenticarUsuario("admin@perfumaria.com", organizacaoAutenticada);
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com", 999L);
            when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(inv -> inv.getArgument(0));

            assertDoesNotThrow(() -> fornecedorService.criar(req));

            ArgumentCaptor<Fornecedor> captor = ArgumentCaptor.forClass(Fornecedor.class);
            verify(fornecedorRepository).save(captor.capture());
            assertSame(organizacaoAutenticada, captor.getValue().getOrganizacao());
            verify(usuarioRepository).findByEmail("admin@perfumaria.com");
            verify(organizacaoRepository, never()).findById(any());
        }

        @Test
        @DisplayName("deve aceitar criação sem email (não chama existsByEmail)")
        void deveAceitarCriacaoSemEmail() {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura", null, 1L);
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(buildOrganizacao(1L)));
            when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            fornecedorService.criar(req);

            // Assert
            verify(fornecedorRepository, never()).existsByEmail(any());
            verify(fornecedorRepository).save(any(Fornecedor.class));
        }

        @Test
        @DisplayName("deve lançar EmailDuplicadoException quando email já cadastrado")
        void deveLancarQuandoEmailDuplicado() {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com", 1L);
            when(fornecedorRepository.existsByEmail("contato@natura.com")).thenReturn(true);

            // Act + Assert
            assertThrows(EmailDuplicadoException.class, () -> fornecedorService.criar(req));
            verify(fornecedorRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando organização não existe")
        void deveLancarQuandoOrganizacaoInexistente() {
            // Arrange
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com", 999L);
            when(fornecedorRepository.existsByEmail("contato@natura.com")).thenReturn(false);
            when(organizacaoRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(DadosInvalidosException.class, () -> fornecedorService.criar(req));
            verify(fornecedorRepository, never()).save(any());
        }
    }

    // ============================================================
    // atualizar()
    // ============================================================
    @Nested
    @DisplayName("atualizar()")
    class Atualizar {

        @Test
        void rejeitaTelefoneDeOutroFornecedor() {
            when(fornecedorRepository.findById(5L)).thenReturn(Optional.of(buildFornecedor(5L, "Natura", "contato@natura.com")));
            when(fornecedorRepository.existsByTelefoneAndIdFornecedorNot("11987654321", 5L)).thenReturn(true);
            assertThrows(TelefoneDuplicadoException.class,
                    () -> fornecedorService.atualizar(5L, buildRequest("Natura", "contato@natura.com", 1L)));
            verify(fornecedorRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve atualizar fornecedor existente com dados válidos")
        void deveAtualizarFornecedorValido() {
            // Arrange
            Fornecedor existente = buildFornecedor(5L, "Natura", "contato@natura.com");
            when(fornecedorRepository.findById(5L)).thenReturn(Optional.of(existente));
            when(fornecedorRepository.existsByEmailAndIdFornecedorNot("novo@natura.com", 5L)).thenReturn(false);
            when(fornecedorRepository.existsByCnpjAndIdFornecedorNot("12345678000195", 5L)).thenReturn(false);
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(buildOrganizacao(1L)));
            when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(inv -> inv.getArgument(0));

            FornecedorRequestDTO req = buildRequest("Natura Cosmética", "novo@natura.com", 1L);

            // Act
            fornecedorService.atualizar(5L, req);

            // Assert
            assertAll(
                    () -> assertEquals("Natura Cosmética", existente.getNome()),
                    () -> assertEquals("12345678000195", existente.getCnpj()),
                    () -> assertEquals("novo@natura.com", existente.getEmail())
            );
        }

        @Test
        @DisplayName("não deve atualizar fornecedor de outra organização")
        void naoDeveAtualizarOutraOrganizacao() {
            Fornecedor deOutraOrganizacao = buildFornecedor(12L, "Outro", "outro@email.com");
            deOutraOrganizacao.setOrganizacao(buildOrganizacao(2L));
            autenticarUsuario("admin@perfumaria.com", buildOrganizacao(1L));
            when(fornecedorRepository.findById(12L)).thenReturn(Optional.of(deOutraOrganizacao));

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> fornecedorService.atualizar(12L, buildRequest("Alterado", "novo@email.com", 1L)));
            verify(fornecedorRepository, never()).save(any(Fornecedor.class));
        }

        @Test
        @DisplayName("deve manter organização do usuário autenticado quando update omite fkOrganizacao")
        void deveUsarOrganizacaoDoUsuarioAutenticado() {
            Organizacao organizacaoAutenticada = buildOrganizacao(7L);
            autenticarUsuario("admin@perfumaria.com", organizacaoAutenticada);
            Fornecedor existente = buildFornecedor(5L, "Natura", "contato@natura.com");
            existente.setOrganizacao(organizacaoAutenticada);
            when(fornecedorRepository.findById(5L)).thenReturn(Optional.of(existente));
            when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(inv -> inv.getArgument(0));
            FornecedorRequestDTO req = buildRequest("Natura Atualizada", "contato@natura.com", null);

            assertDoesNotThrow(() -> fornecedorService.atualizar(5L, req));

            assertSame(organizacaoAutenticada, existente.getOrganizacao());
            verify(usuarioRepository).findByEmail("admin@perfumaria.com");
            verify(organizacaoRepository, never()).findById(any());
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando fornecedor não existe")
        void deveLancarQuandoFornecedorNaoExiste() {
            // Arrange
            when(fornecedorRepository.findById(999L)).thenReturn(Optional.empty());
            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com", 1L);

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> fornecedorService.atualizar(999L, req));
            verify(fornecedorRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar EmailDuplicadoException quando email pertence a outro fornecedor")
        void deveLancarQuandoEmailDuplicado() {
            // Arrange
            Fornecedor existente = buildFornecedor(5L, "Natura", "contato@natura.com");
            when(fornecedorRepository.findById(5L)).thenReturn(Optional.of(existente));
            when(fornecedorRepository.existsByEmailAndIdFornecedorNot("outro@x.com", 5L)).thenReturn(true);

            FornecedorRequestDTO req = buildRequest("Natura", "outro@x.com", 1L);

            // Act + Assert
            assertThrows(EmailDuplicadoException.class, () -> fornecedorService.atualizar(5L, req));
            verify(fornecedorRepository, never()).save(any());
        }

        @Test
        @DisplayName("não deve verificar duplicidade quando email é null")
        void naoDeveVerificarEmailQuandoEmailNulo() {
            // Arrange
            Fornecedor existente = buildFornecedor(5L, "Natura", "contato@natura.com");
            when(fornecedorRepository.findById(5L)).thenReturn(Optional.of(existente));
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(buildOrganizacao(1L)));
            when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(inv -> inv.getArgument(0));

            FornecedorRequestDTO req = buildRequest("Natura", null, 1L);

            // Act
            fornecedorService.atualizar(5L, req);

            // Assert
            verify(fornecedorRepository, never()).existsByEmailAndIdFornecedorNot(any(), any());
            verify(fornecedorRepository).save(any(Fornecedor.class));
        }

        @Test
        @DisplayName("deve criar novo endereço quando fornecedor não tem endereço e request tem endereço")
        void deveCriarEnderecoQuandoFornecedorSemEndereco() {
            // Arrange
            Fornecedor existente = buildFornecedor(5L, "Natura", "contato@natura.com");
            // existente.getEndereco() is null by default
            when(fornecedorRepository.findById(5L)).thenReturn(Optional.of(existente));
            when(fornecedorRepository.existsByEmailAndIdFornecedorNot("contato@natura.com", 5L)).thenReturn(false);
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(buildOrganizacao(1L)));
            when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(inv -> inv.getArgument(0));

            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com", 1L);
            req.setEndereco(buildEnderecoRequest());

            // Act
            fornecedorService.atualizar(5L, req);

            // Assert
            assertNotNull(existente.getEndereco());
            assertEquals("Rua das Flores", existente.getEndereco().getLogradouro());
        }

        @Test
        @DisplayName("deve atualizar endereço existente quando fornecedor e request têm endereço")
        void deveAtualizarEnderecoExistente() {
            // Arrange
            Fornecedor existente = buildFornecedor(5L, "Natura", "contato@natura.com");
            Endereco enderecoAtual = new Endereco();
            enderecoAtual.setLogradouro("Av. Paulista");
            existente.setEndereco(enderecoAtual);
            when(fornecedorRepository.findById(5L)).thenReturn(Optional.of(existente));
            when(fornecedorRepository.existsByEmailAndIdFornecedorNot("contato@natura.com", 5L)).thenReturn(false);
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(buildOrganizacao(1L)));
            when(fornecedorRepository.save(any(Fornecedor.class))).thenAnswer(inv -> inv.getArgument(0));

            FornecedorRequestDTO req = buildRequest("Natura", "contato@natura.com", 1L);
            req.setEndereco(buildEnderecoRequest());

            // Act
            fornecedorService.atualizar(5L, req);

            // Assert
            assertSame(enderecoAtual, existente.getEndereco());
            assertEquals("Rua das Flores", existente.getEndereco().getLogradouro());
        }
    }

    private void autenticarUsuario(String email, Organizacao organizacao) {
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setOrganizacao(organizacao);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null, Collections.emptyList()));
        when(usuarioRepository.findByEmail(email)).thenReturn(Optional.of(usuario));
    }

    // ============================================================
    // remover()
    // ============================================================
    @Nested
    @DisplayName("remover()")
    class Remover {

        @Test
        @DisplayName("deve excluir fornecedor existente (deleção física)")
        void deveExcluirFornecedorExistente() {
            // Arrange
            when(fornecedorRepository.findById(7L)).thenReturn(Optional.of(buildFornecedor(7L, "Natura", "natura@email.com")));

            // Act
            fornecedorService.remover(7L);

            // Assert
            verify(fornecedorRepository, times(1)).delete(any(Fornecedor.class));
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando fornecedor não existe")
        void deveLancarQuandoFornecedorNaoExiste() {
            // Arrange
            when(fornecedorRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> fornecedorService.remover(999L));
            verify(fornecedorRepository, never()).deleteById(any(Long.class));
        }

        @Test
        @DisplayName("não deve remover fornecedor de outra organização")
        void naoDeveRemoverOutraOrganizacao() {
            Fornecedor deOutraOrganizacao = buildFornecedor(12L, "Outro", "outro@email.com");
            deOutraOrganizacao.setOrganizacao(buildOrganizacao(2L));
            autenticarUsuario("admin@perfumaria.com", buildOrganizacao(1L));
            when(fornecedorRepository.findById(12L)).thenReturn(Optional.of(deOutraOrganizacao));

            assertThrows(RecursoNaoEncontradoException.class, () -> fornecedorService.remover(12L));
            verify(fornecedorRepository, never()).delete(any(Fornecedor.class));
        }
    }
}
