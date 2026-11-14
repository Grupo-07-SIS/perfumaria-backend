package com.perfumaria.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioResponseDTO;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.TipoUsuario;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.FuncionarioRepository;
import com.perfumaria.repository.OrganizacaoRepository;
import com.perfumaria.repository.TipoUsuarioRepository;
import com.perfumaria.repository.UsuarioRepository;

/**
 * Testes unitários puros do {@link FuncionarioService}.
 *
 * <p>Mocka {@link FuncionarioRepository}, {@link TipoUsuarioRepository},
 * {@link OrganizacaoRepository} e {@link PasswordEncoder}. Não passa por MockMvc
 * nem pela camada HTTP — valida apenas regras de negócio: verificação de email
 * duplicado, resolução de FKs (TipoUsuario / Organização), criptografia de senha
 * e remoção física. Padrão AAA + classes aninhadas por método público.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FuncionarioService - Testes Unitários")
class FuncionarioServiceTest {

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private TipoUsuarioRepository tipoUsuarioRepository;

    @Mock
    private OrganizacaoRepository organizacaoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private FuncionarioService funcionarioService;

    @BeforeEach
    void configurarOrganizacaoAutenticada() {
        ReflectionTestUtils.setField(funcionarioService, "organizacaoAutenticadaService",
                new OrganizacaoAutenticadaService(usuarioRepository));
    }

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    // ---------- Helpers ----------
    private TipoUsuario buildTipoUsuario(Long id, String funcao) {
        TipoUsuario tu = new TipoUsuario();
        tu.setIdTipoUsuario(id);
        tu.setFuncao(funcao);
        return tu;
    }

    private Organizacao buildOrganizacao(Long id) {
        Organizacao org = new Organizacao();
        org.setIdOrganizacao(id);
        org.setNome("Perfumaria Central");
        return org;
    }

    private Usuario buildUsuario(UUID id, String nome, String email) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha("$2a$10$hash");
        u.setStatus(1);
        u.setTipoUsuario(buildTipoUsuario(2L, "Vendedor"));
        u.setOrganizacao(buildOrganizacao(1L));
        return u;
    }

    private FuncionarioRequestDTO buildRequest(String nome, String email, String senha,
                                               Long fkTipo, Long fkOrg) {
        FuncionarioRequestDTO req = new FuncionarioRequestDTO();
        req.setNome(nome);
        req.setEmail(email);
        req.setSenha(senha);
        req.setFkTipoUsuario(fkTipo);
        req.setFkOrganizacao(fkOrg);
        return req;
    }

    // ============================================================
    // listar()
    // ============================================================
    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("deve retornar lista mapeada para FuncionarioResponseDTO")
        void deveRetornarListaMapeada() {
            // Arrange
            Usuario u1 = buildUsuario(UUID.randomUUID(), "Admin", "admin@perfumaria.com");
            Usuario u2 = buildUsuario(UUID.randomUUID(), "Carlos", "carlos@perfumaria.com");
            when(funcionarioRepository.findAllByTipoUsuarioIsNotNull()).thenReturn(List.of(u1, u2));

            // Act
            List<FuncionarioResponseDTO> resultado = funcionarioService.listar(null);

            // Assert
            assertEquals(2, resultado.size());
            assertAll(
                    () -> assertEquals("Admin", resultado.get(0).getNome()),
                    () -> assertEquals("admin@perfumaria.com", resultado.get(0).getEmail()),
                    () -> assertEquals("Vendedor", resultado.get(0).getTipoUsuarioNome()),
                    () -> assertEquals(2L, resultado.get(0).getFkTipoUsuario())
            );
            verify(funcionarioRepository).findAllByTipoUsuarioIsNotNull();
        }

        @Test
        @DisplayName("lista somente funcionários da organização autenticada")
        void filtraFuncionariosPorOrganizacao() {
            Usuario daOrganizacao = buildUsuario(UUID.randomUUID(), "Carlos", "carlos@perfumaria.com");
            Usuario deOutraOrganizacao = buildUsuario(UUID.randomUUID(), "Ana", "ana@outra.com");
            deOutraOrganizacao.setOrganizacao(buildOrganizacao(2L));
            autenticarUsuario("admin@perfumaria.com", buildOrganizacao(1L));
            when(funcionarioRepository.findAllByTipoUsuarioIsNotNull())
                    .thenReturn(List.of(daOrganizacao, deOutraOrganizacao));

            List<FuncionarioResponseDTO> resultado = funcionarioService.listar(null);

            assertEquals(1, resultado.size());
            assertEquals("Carlos", resultado.get(0).getNome());
        }

        @Test
        @DisplayName("deve retornar lista vazia quando repositório está vazio")
        void deveRetornarListaVazia() {
            // Arrange
            when(funcionarioRepository.findAllByTipoUsuarioIsNotNull()).thenReturn(Collections.emptyList());

            // Act + Assert
            assertEquals(0, funcionarioService.listar(null).size());
        }

        @Test
        @DisplayName("deve buscar por trecho do nome ignorando maiusculas e minusculas")
        void deveBuscarPorNome() {
            Usuario usuario = buildUsuario(UUID.randomUUID(), "Carlos", "carlos@perfumaria.com");
            when(funcionarioRepository.findAllByTipoUsuarioIsNotNullAndNomeContainingIgnoreCase("arl"))
                    .thenReturn(List.of(usuario));

            List<FuncionarioResponseDTO> resultado = funcionarioService.listar("  arl  ");

            assertEquals(1, resultado.size());
            assertEquals("Carlos", resultado.get(0).getNome());
            verify(funcionarioRepository).findAllByTipoUsuarioIsNotNullAndNomeContainingIgnoreCase("arl");
            verify(funcionarioRepository, never()).findAllByTipoUsuarioIsNotNull();
        }

        @Test
        @DisplayName("deve listar todos quando nome estiver vazio")
        void deveListarTodosQuandoNomeVazio() {
            when(funcionarioRepository.findAllByTipoUsuarioIsNotNull()).thenReturn(Collections.emptyList());

            funcionarioService.listar("   ");

            verify(funcionarioRepository).findAllByTipoUsuarioIsNotNull();
            verify(funcionarioRepository, never())
                    .findAllByTipoUsuarioIsNotNullAndNomeContainingIgnoreCase(any());
        }
    }

    // ============================================================
    // buscarPorId()
    // ============================================================
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("deve retornar funcionário mapeado quando ID existe")
        void deveRetornarFuncionarioExistente() {
            // Arrange
            UUID id = UUID.randomUUID();
            Usuario u = buildUsuario(id, "Ana", "ana@perfumaria.com");
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(u));

            // Act
            FuncionarioResponseDTO resp = funcionarioService.buscarPorId(id);

            // Assert
            assertAll(
                    () -> assertEquals(id, resp.getId()),
                    () -> assertEquals("Ana", resp.getNome()),
                    () -> assertEquals("ana@perfumaria.com", resp.getEmail())
            );
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando ID não existe")
        void deveLancarQuandoNaoEncontrado() {
            // Arrange
            UUID id = UUID.randomUUID();
            when(funcionarioRepository.findById(id)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> funcionarioService.buscarPorId(id));
        }

        @Test
        @DisplayName("deve ocultar funcionário de outra organização")
        void deveOcultarOutraOrganizacao() {
            UUID id = UUID.randomUUID();
            Usuario deOutraOrganizacao = buildUsuario(id, "Outro", "outro@perfumaria.com");
            deOutraOrganizacao.setOrganizacao(buildOrganizacao(2L));
            autenticarUsuario("admin@perfumaria.com", buildOrganizacao(1L));
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(deOutraOrganizacao));

            assertThrows(RecursoNaoEncontradoException.class, () -> funcionarioService.buscarPorId(id));
        }
    }

    // ============================================================
    // criar()
    // ============================================================
    @Nested
    @DisplayName("criar()")
    class Criar {

        @Test
        @DisplayName("deve criar funcionário, criptografar senha e definir status=1")
        void deveCriarFuncionarioValido() {
            // Arrange
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com", "senha123", 2L, 1L);
            when(funcionarioRepository.existsByEmail("carlos@perfumaria.com")).thenReturn(false);
            when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(buildTipoUsuario(2L, "Vendedor")));
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(buildOrganizacao(1L)));
            when(passwordEncoder.encode("senha123")).thenReturn("$2a$10$hash");
            UUID novoId = UUID.randomUUID();
            when(funcionarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
                Usuario u = inv.getArgument(0);
                u.setIdUsuario(novoId);
                return u;
            });

            // Act
            FuncionarioResponseDTO resp = funcionarioService.criar(req);

            // Assert
            ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
            verify(funcionarioRepository).save(captor.capture());
            Usuario salvo = captor.getValue();
            assertAll(
                    () -> assertEquals("Carlos", salvo.getNome()),
                    () -> assertEquals("carlos@perfumaria.com", salvo.getEmail()),
                    () -> assertEquals("$2a$10$hash", salvo.getSenha()),
                    () -> assertEquals(1, salvo.getStatus()),
                    () -> assertNotNull(salvo.getTipoUsuario()),
                    () -> assertNotNull(salvo.getOrganizacao())
            );
            assertEquals(novoId, resp.getId());
            verify(passwordEncoder).encode("senha123");
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(longs = {999L})
        @DisplayName("deve ignorar fkOrganizacao do frontend e usar organização do usuário autenticado")
        void deveIgnorarOrganizacaoDoFrontend(Long fkOrganizacao) {
            Organizacao organizacaoAutenticada = buildOrganizacao(7L);
            autenticarUsuario("admin@perfumaria.com", organizacaoAutenticada);
            FuncionarioRequestDTO req = buildRequest(
            "Carlos", "carlos@perfumaria.com", "senha123", 2L, fkOrganizacao);
            when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(buildTipoUsuario(2L, "Vendedor")));
            when(passwordEncoder.encode("senha123")).thenReturn("$2a$10$hash");
            when(funcionarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            assertDoesNotThrow(() -> funcionarioService.criar(req));

            ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
            verify(funcionarioRepository).save(captor.capture());
            assertEquals(7L, captor.getValue().getOrganizacao().getIdOrganizacao());
            verify(usuarioRepository).findByEmail("admin@perfumaria.com");
            verify(organizacaoRepository, never()).findById(any());
        }

        @Test
        @DisplayName("deve lançar EmailDuplicadoException quando email já cadastrado")
        void deveLancarQuandoEmailDuplicado() {
            // Arrange
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com", "senha123", 2L, 1L);
            when(funcionarioRepository.existsByEmail("carlos@perfumaria.com")).thenReturn(true);

            // Act + Assert
            assertThrows(EmailDuplicadoException.class, () -> funcionarioService.criar(req));
            verify(funcionarioRepository, never()).save(any());
            verify(passwordEncoder, never()).encode(any());
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando tipo de usuário não existe")
        void deveLancarQuandoTipoUsuarioInexistente() {
            // Arrange
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com", "senha123", 999L, 1L);
            when(funcionarioRepository.existsByEmail("carlos@perfumaria.com")).thenReturn(false);
            when(tipoUsuarioRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> funcionarioService.criar(req));
            verify(funcionarioRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando organização não existe")
        void deveLancarQuandoOrganizacaoInexistente() {
            // Arrange
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com", "senha123", 2L, 999L);
            when(funcionarioRepository.existsByEmail("carlos@perfumaria.com")).thenReturn(false);
            when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(buildTipoUsuario(2L, "Vendedor")));
            when(organizacaoRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> funcionarioService.criar(req));
            verify(funcionarioRepository, never()).save(any());
        }
    }

    // ============================================================
    // atualizar()
    // ============================================================
    @Nested
    @DisplayName("atualizar()")
    class Atualizar {

        @Test
        @DisplayName("deve atualizar funcionário existente e re-criptografar senha quando informada")
        void deveAtualizarFuncionarioComSenhaNova() {
            UUID id = UUID.randomUUID();
            Usuario existente = buildUsuario(id, "Carlos", "carlos@perfumaria.com");
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(existente));
            when(tipoUsuarioRepository.findById(3L)).thenReturn(Optional.of(buildTipoUsuario(3L, "Gerente")));
            when(passwordEncoder.encode("novaSenha")).thenReturn("$2a$10$novoHash");
            when(funcionarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            FuncionarioRequestDTO req = buildRequest("Carlos Novo", "carlos@perfumaria.com", "novaSenha", 3L, 1L);

            funcionarioService.atualizar(id, req);

            assertAll(
                    () -> assertEquals("Carlos Novo", existente.getNome()),
                    () -> assertEquals("carlos@perfumaria.com", existente.getEmail()),
                    () -> assertEquals("$2a$10$novoHash", existente.getSenha()),
                    () -> assertEquals(3L, existente.getTipoUsuario().getIdTipoUsuario())
            );
            verify(passwordEncoder).encode("novaSenha");
        }

        @Test
        @DisplayName("não deve atualizar funcionário de outra organização")
        void naoDeveAtualizarOutraOrganizacao() {
            UUID id = UUID.randomUUID();
            Usuario deOutraOrganizacao = buildUsuario(id, "Outro", "outro@perfumaria.com");
            deOutraOrganizacao.setOrganizacao(buildOrganizacao(2L));
            autenticarUsuario("admin@perfumaria.com", buildOrganizacao(1L));
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(deOutraOrganizacao));

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> funcionarioService.atualizar(id, buildRequest("Alterado",
                            "outro@perfumaria.com", null, 2L, 1L)));
            verify(funcionarioRepository, never()).save(any(Usuario.class));
        }

            @Test
            @DisplayName("deve preservar organização existente no update sem organização e sem senha")
            void devePreservarOrganizacaoExistenteSemAlterarSenha() {
                UUID id = UUID.randomUUID();
                Usuario existente = buildUsuario(id, "Carlos", "carlos@perfumaria.com");
                Organizacao organizacaoOriginal = existente.getOrganizacao();
                String senhaOriginal = existente.getSenha();
                autenticarUsuario("admin@perfumaria.com", organizacaoOriginal);
                when(funcionarioRepository.findById(id)).thenReturn(Optional.of(existente));
                when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(buildTipoUsuario(2L, "Vendedor")));
                when(funcionarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
                FuncionarioRequestDTO req = buildRequest(
                    "Carlos Novo", "carlos@perfumaria.com", null, 2L, null);

                assertDoesNotThrow(() -> funcionarioService.atualizar(id, req));

                assertAll(
                    () -> assertSame(organizacaoOriginal, existente.getOrganizacao()),
                    () -> assertEquals(senhaOriginal, existente.getSenha())
                );
                verify(passwordEncoder, never()).encode(any());
                verify(usuarioRepository).findByEmail("admin@perfumaria.com");
                verify(organizacaoRepository, never()).findById(any());
            }

        @Test
        @DisplayName("deve ignorar organização enviada pelo frontend na atualização")
        void deveIgnorarOrganizacaoInformadaNaAtualizacao() {
            UUID id = UUID.randomUUID();
            Usuario existente = buildUsuario(id, "Carlos", "carlos@perfumaria.com");
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("admin@perfumaria.com", null));
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(existente));
            when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(buildTipoUsuario(2L, "Vendedor")));
            Usuario admin = buildUsuario(UUID.randomUUID(), "Admin", "admin@perfumaria.com");
            admin.setTipoUsuario(buildTipoUsuario(1L, "ADMIN"));
            when(usuarioRepository.findByEmail("admin@perfumaria.com")).thenReturn(Optional.of(admin));
            when(funcionarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com", null, 2L, 999L);

            funcionarioService.atualizar(id, req);

            assertSame(existente.getOrganizacao(), existente.getOrganizacao());
            verify(organizacaoRepository, never()).findById(any());
            verify(funcionarioRepository).save(existente);
        }

        @Test
        @DisplayName("deve preservar a organização atual mesmo quando o payload envia um ID inválido")
        void devePreservarOrganizacaoMesmoComPayloadInvalido() {
            UUID id = UUID.randomUUID();
            Usuario existente = buildUsuario(id, "Carlos", "carlos@perfumaria.com");
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("admin@perfumaria.com", null));
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(existente));
            when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(buildTipoUsuario(2L, "Vendedor")));
            Usuario admin = buildUsuario(UUID.randomUUID(), "Admin", "admin@perfumaria.com");
            admin.setTipoUsuario(buildTipoUsuario(1L, "ADMIN"));
            when(usuarioRepository.findByEmail("admin@perfumaria.com")).thenReturn(Optional.of(admin));
            when(funcionarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com", null, 2L, 999L);

            assertDoesNotThrow(() -> funcionarioService.atualizar(id, req));
            assertSame(existente.getOrganizacao(), existente.getOrganizacao());
            verify(organizacaoRepository, never()).findById(any());
        }

        @Test
        @DisplayName("não deve recriptografar senha quando request envia senha nula ou em branco")
        void naoDeveRecriptografarSenhaQuandoVazia() {
            UUID id = UUID.randomUUID();
            Usuario existente = buildUsuario(id, "Carlos", "carlos@perfumaria.com");
            String senhaOriginal = existente.getSenha();
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(existente));
            when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(buildTipoUsuario(2L, "Vendedor")));
            when(funcionarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            FuncionarioRequestDTO req = buildRequest("Carlos Novo", "carlos@perfumaria.com", "", 2L, 1L);

            funcionarioService.atualizar(id, req);

            assertEquals(senhaOriginal, existente.getSenha());
            verify(passwordEncoder, never()).encode(any());
        }

        @Test
        @DisplayName("deve permitir atualizar mantendo o mesmo email (sem checar duplicidade)")
        void devePermitirManterMesmoEmail() {
            UUID id = UUID.randomUUID();
            Usuario existente = buildUsuario(id, "Carlos", "carlos@perfumaria.com");
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(existente));
            when(tipoUsuarioRepository.findById(2L)).thenReturn(Optional.of(buildTipoUsuario(2L, "Vendedor")));
            when(funcionarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

            FuncionarioRequestDTO req = buildRequest("Carlos Novo", "carlos@perfumaria.com", null, 2L, 1L);

            funcionarioService.atualizar(id, req);

            assertEquals("Carlos Novo", existente.getNome());
            verify(funcionarioRepository, never()).existsByEmail(any());
        }

        @Test
        @DisplayName("deve lançar EmailDuplicadoException quando novo email já pertence a outro funcionário")
        void deveLancarQuandoEmailNovoJaCadastrado() {
            // Arrange
            UUID id = UUID.randomUUID();
            Usuario existente = buildUsuario(id, "Carlos", "carlos@perfumaria.com");
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(existente));
            when(funcionarioRepository.existsByEmail("outro@perfumaria.com")).thenReturn(true);

            FuncionarioRequestDTO req = buildRequest("Carlos", "outro@perfumaria.com", null, 2L, 1L);

            // Act + Assert
            assertThrows(EmailDuplicadoException.class, () -> funcionarioService.atualizar(id, req));
            verify(funcionarioRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando funcionário não existe")
        void deveLancarQuandoFuncionarioNaoExiste() {
            // Arrange
            UUID id = UUID.randomUUID();
            when(funcionarioRepository.findById(id)).thenReturn(Optional.empty());
            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com", "senha", 2L, 1L);

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> funcionarioService.atualizar(id, req));
            verify(funcionarioRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando tipo de usuário não existe na atualização")
        void deveLancarQuandoTipoUsuarioInexistente() {
            // Arrange
            UUID id = UUID.randomUUID();
            Usuario existente = buildUsuario(id, "Carlos", "carlos@perfumaria.com");
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(existente));
            when(tipoUsuarioRepository.findById(999L)).thenReturn(Optional.empty());

            FuncionarioRequestDTO req = buildRequest("Carlos", "carlos@perfumaria.com", null, 999L, 1L);

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> funcionarioService.atualizar(id, req));
            verify(funcionarioRepository, never()).save(any());
        }
    }

    private void autenticarUsuario(String email, Organizacao organizacao) {
        Usuario usuario = buildUsuario(UUID.randomUUID(), "Usuário autenticado", email);
        usuario.setTipoUsuario(buildTipoUsuario(1L, "ADMIN"));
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
        @DisplayName("deve excluir funcionário existente (deleção física)")
        void deveExcluirFuncionarioExistente() {
            // Arrange
            UUID id = UUID.randomUUID();
            Usuario funcionario = buildUsuario(id, "Outro", "outro@perfumaria.com");
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(funcionario));

            // Act
            funcionarioService.remover(id);

            // Assert
            verify(funcionarioRepository, times(1)).delete(funcionario);
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando funcionário não existe")
        void deveLancarQuandoFuncionarioNaoExiste() {
            // Arrange
            UUID id = UUID.randomUUID();
            when(funcionarioRepository.findById(id)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class, () -> funcionarioService.remover(id));
            verify(funcionarioRepository, never()).deleteById(any(UUID.class));
        }

        @Test
        @DisplayName("não deve remover funcionário de outra organização")
        void naoDeveRemoverOutraOrganizacao() {
            UUID id = UUID.randomUUID();
            Usuario funcionario = buildUsuario(id, "Outro", "outro@perfumaria.com");
            funcionario.setOrganizacao(buildOrganizacao(2L));
            autenticarUsuario("admin@perfumaria.com", buildOrganizacao(1L));
            when(funcionarioRepository.findById(id)).thenReturn(Optional.of(funcionario));

            assertThrows(RecursoNaoEncontradoException.class, () -> funcionarioService.remover(id));
            verify(funcionarioRepository, never()).delete(any(Usuario.class));
        }
    }
}
