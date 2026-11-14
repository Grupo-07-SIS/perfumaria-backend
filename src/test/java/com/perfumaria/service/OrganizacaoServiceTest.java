package com.perfumaria.service;

import com.perfumaria.dto.organizacao.OrganizacaoRequestDTO;
import com.perfumaria.dto.organizacao.OrganizacaoResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.TipoUsuario;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.OrganizacaoRepository;
import com.perfumaria.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários do {@link OrganizacaoService} (padrão TDD / AAA).
 *
 * <p>Mocka o {@link OrganizacaoRepository}. Não passa pela camada HTTP nem por
 * MockMvc — valida apenas as regras de negócio dos métodos
 * {@code buscarPorId(Long)} e {@code atualizarLimite(Long, OrganizacaoRequestDTO)}.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrganizacaoService - Testes Unitários")
class OrganizacaoServiceTest {

    @Mock
    private OrganizacaoRepository organizacaoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private OrganizacaoService organizacaoService;

    @AfterEach
    void limparContextoSeguranca() {
        SecurityContextHolder.clearContext();
    }

    // ---------- Helpers ----------
    private Organizacao buildOrganizacao(Long id, String nome, Integer limite) {
        Organizacao org = new Organizacao();
        org.setIdOrganizacao(id);
        org.setNome(nome);
        org.setLimite(limite);
        return org;
    }

    private OrganizacaoRequestDTO buildRequest(Integer limite) {
        OrganizacaoRequestDTO req = new OrganizacaoRequestDTO();
        req.setNome("Perfumaria Central");
        req.setLimite(limite);
        return req;
    }

    private Usuario buildUsuarioComOrganizacao(Long orgId, String email) {
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        TipoUsuario tipoUsuario = new TipoUsuario();
        tipoUsuario.setFuncao("ADMIN");
        usuario.setTipoUsuario(tipoUsuario);
        Organizacao org = new Organizacao();
        org.setIdOrganizacao(orgId);
        usuario.setOrganizacao(org);
        return usuario;
    }

    // ============================================================
    // buscarPorId()
    // ============================================================
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("deve retornar organização mapeada quando ID existe")
        void deveRetornarOrganizacaoExistente() {
            // Arrange
            Organizacao org = buildOrganizacao(1L, "Perfumaria Central", 100);
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(org));

            // Act
            OrganizacaoResponseDTO resp = organizacaoService.buscarPorId(1L);

            // Assert
            assertAll(
                    () -> assertNotNull(resp),
                    () -> assertEquals(1L, resp.getIdOrganizacao()),
                    () -> assertEquals("Perfumaria Central", resp.getNome()),
                    () -> assertEquals(100, resp.getLimite())
            );
            verify(organizacaoRepository).findById(1L);
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando ID não existe")
        void deveLancarQuandoNaoEncontrado() {
            // Arrange
            when(organizacaoRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class,
                    () -> organizacaoService.buscarPorId(999L));
        }

        @Test
        @DisplayName("deve negar acesso quando usuario autenticado tenta consultar outra organização")
        void deveNegarAcessoAOutraOrganizacao() {
            Organizacao orgA = buildOrganizacao(1L, "A", 100);
            Organizacao orgB = buildOrganizacao(2L, "B", 100);
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken("admin@a.com", null));
            when(organizacaoRepository.findById(2L)).thenReturn(Optional.of(orgB));
            when(usuarioRepository.findByEmail("admin@a.com")).thenReturn(Optional.of(buildUsuarioComOrganizacao(1L, "admin@a.com")));

            assertThrows(AccessDeniedException.class, () -> organizacaoService.buscarPorId(2L));
        }
    }

    // ============================================================
    // atualizarLimite()
    // ============================================================
    @Nested
    @DisplayName("atualizarLimite()")
    class AtualizarLimite {

        @Test
        @DisplayName("deve atualizar limite quando organização existe e payload é válido")
        void deveAtualizarLimiteValido() {
            // Arrange
            Organizacao existente = buildOrganizacao(1L, "Perfumaria Central", 100);
            OrganizacaoRequestDTO req = buildRequest(250);
            when(organizacaoRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(organizacaoRepository.save(any(Organizacao.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            // Act
            OrganizacaoResponseDTO resp = organizacaoService.atualizarLimite(1L, req);

            // Assert
            ArgumentCaptor<Organizacao> captor = ArgumentCaptor.forClass(Organizacao.class);
            verify(organizacaoRepository).save(captor.capture());
            assertAll(
                    () -> assertEquals(1L, resp.getIdOrganizacao()),
                    () -> assertEquals("Perfumaria Central", resp.getNome()),
                    () -> assertEquals(250, resp.getLimite()),
                    () -> assertEquals(250, captor.getValue().getLimite())
            );
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando organização não existe")
        void deveLancarQuandoOrganizacaoNaoExiste() {
            // Arrange
            OrganizacaoRequestDTO req = buildRequest(50);
            when(organizacaoRepository.findById(999L)).thenReturn(Optional.empty());

            // Act + Assert
            assertThrows(RecursoNaoEncontradoException.class,
                    () -> organizacaoService.atualizarLimite(999L, req));
            verify(organizacaoRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando request é nulo")
        void deveLancarQuandoRequestNulo() {
            // Act + Assert
            assertThrows(DadosInvalidosException.class,
                    () -> organizacaoService.atualizarLimite(1L, null));
            verify(organizacaoRepository, never()).save(any());
            verify(organizacaoRepository, never()).findById(any());
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando limite é nulo")
        void deveLancarQuandoLimiteNulo() {
            // Arrange
            OrganizacaoRequestDTO req = buildRequest(null);

            // Act + Assert
            assertThrows(DadosInvalidosException.class,
                    () -> organizacaoService.atualizarLimite(1L, req));
            verify(organizacaoRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando limite é zero")
        void deveLancarQuandoLimiteZero() {
            // Arrange
            OrganizacaoRequestDTO req = buildRequest(0);

            // Act + Assert
            assertThrows(DadosInvalidosException.class,
                    () -> organizacaoService.atualizarLimite(1L, req));
            verify(organizacaoRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando limite é negativo")
        void deveLancarQuandoLimiteNegativo() {
            // Arrange
            OrganizacaoRequestDTO req = buildRequest(-5);

            // Act + Assert
            assertThrows(DadosInvalidosException.class,
                    () -> organizacaoService.atualizarLimite(1L, req));
            verify(organizacaoRepository, never()).save(any());
        }
    }
}
