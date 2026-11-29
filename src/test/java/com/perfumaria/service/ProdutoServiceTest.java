package com.perfumaria.service;

import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Produto;
import com.perfumaria.model.TipoProduto;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.DecantsPrecoRepository;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.TipoProdutoRepository;
import com.perfumaria.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.util.ReflectionTestUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProdutoService - Testes Unitários")
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private TipoProdutoRepository tipoProdutoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private DecantsPrecoRepository decantsPrecoRepository;

    @Mock
    private BodySplashPrecoRepository bodySplashPrecoRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @BeforeEach
    void configurarOrganizacaoAutenticada() {
        ReflectionTestUtils.setField(produtoService, "organizacaoAutenticadaService",
                new OrganizacaoAutenticadaService(usuarioRepository));
        TipoProduto perfume = new TipoProduto();
        perfume.setIdTipoProduto(1L);
        perfume.setCodigo("PERFUME");
        perfume.setDescricao("Perfume");
        lenient().when(tipoProdutoRepository.findByCodigoIgnoreCase("PERFUME")).thenReturn(Optional.of(perfume));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // ---- helpers ----

    private Organizacao buildOrganizacao() {
        Organizacao org = new Organizacao();
        org.setIdOrganizacao(1L);
        org.setNome("Perfumaria Central");
        return org;
    }

    private Usuario buildUsuario(Organizacao org) {
        Usuario u = new Usuario();
        u.setEmail("admin@test.com");
        u.setOrganizacao(org);
        return u;
    }

    private Categoria buildCategoria() {
        Categoria c = new Categoria();
        c.setIdCategoria(1L);
        c.setNome("Amadeirados");
        return c;
    }

    private Produto buildProduto(Long id) {
        Produto p = new Produto();
        p.setIdProduto(id);
        p.setNome("Produto Teste");
        p.setMarca("Marca");
        p.setDataCadastro(LocalDate.now());
        p.setStatus(1);
        p.setCategoria(buildCategoria());
        TipoProduto tipoProduto = new TipoProduto();
        tipoProduto.setIdTipoProduto(1L);
        tipoProduto.setCodigo("PERFUME");
        p.setTipoProduto(tipoProduto);
        p.setOrganizacao(buildOrganizacao());
        p.setPrecoPago(30.0);
        p.setPrecoVenda(50.0);
        return p;
    }

    private ProdutoRequestDTO buildRequest() {
        ProdutoRequestDTO req = new ProdutoRequestDTO();
        req.setNome("Produto Teste");
        req.setMarca("Marca");
        req.setFkCategoria(1L);
        req.setPrecoVenda(50.0);
        req.setPrecoCompra(30.0);
        req.setVolume(100.0);
        return req;
    }

    private void setAuthentication(String email) {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                email, null, Collections.emptyList());
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);
    }

    // ============================================================
    // listar()
    // ============================================================
    @Nested
    @DisplayName("listar()")
    class Listar {

        @ParameterizedTest
        @CsvSource({"categoriaNome,categoria.nome", "volume,volume", "precoCompra,precoPago", "margem,margem"})
        void deveOrdenarColunasDaTabela(String campo, String propriedade) {
            when(produtoRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(Page.empty());

            for (Sort.Direction direcao : Sort.Direction.values()) {
                produtoService.listar(1, 10, null, null, null, null, campo + "," + direcao.name());
                verify(produtoRepository).findAll(any(Specification.class), argThat((Pageable pageable) ->
                        pageable.getPageNumber() == 1 && pageable.getPageSize() == 10
                                && pageable.getSort().getOrderFor(propriedade) != null
                                && pageable.getSort().getOrderFor(propriedade).getDirection() == direcao
                                && pageable.getSort().getOrderFor("idProduto") != null));
            }
        }

        @Test
        @DisplayName("deve retornar lista mapeada")
        void deveRetornarListaMapeada() {
            when(produtoRepository.findAll()).thenReturn(List.of(buildProduto(1L)));
            List<ProdutoResponseDTO> result = produtoService.listar();
            assertEquals(1, result.size());
            assertEquals(1L, result.get(0).getId());
        }

        @Test
        @DisplayName("deve retornar lista vazia quando repositório vazio")
        void deveRetornarListaVazia() {
            when(produtoRepository.findAll()).thenReturn(Collections.emptyList());
            assertEquals(0, produtoService.listar().size());
        }
    }

    // ============================================================
    // buscarPorId()
    // ============================================================
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("deve retornar produto quando ID existe")
        void deveRetornarProdutoExistente() {
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(buildProduto(1L)));
            assertNotNull(produtoService.buscarPorId(1L));
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando ID não existe")
        void deveLancarQuandoNaoEncontrado() {
            when(produtoRepository.findById(999L)).thenReturn(Optional.empty());
            assertThrows(RecursoNaoEncontradoException.class, () -> produtoService.buscarPorId(999L));
        }

        @Test
        @DisplayName("deve ocultar produto pertencente a outra organização")
        void deveOcultarProdutoDeOutraOrganizacao() {
            Organizacao outraOrganizacao = new Organizacao();
            outraOrganizacao.setIdOrganizacao(2L);
            Produto produtoDeOutraOrganizacao = buildProduto(2L);
            produtoDeOutraOrganizacao.setOrganizacao(outraOrganizacao);
            setAuthentication("admin@test.com");
            when(usuarioRepository.findByEmail("admin@test.com"))
                    .thenReturn(Optional.of(buildUsuario(buildOrganizacao())));
            when(produtoRepository.findById(2L)).thenReturn(Optional.of(produtoDeOutraOrganizacao));

            assertThrows(RecursoNaoEncontradoException.class, () -> produtoService.buscarPorId(2L));
        }
    }

    // ============================================================
    // criar()
    // ============================================================
    @Nested
    @DisplayName("criar()")
    class Criar {

        @Test
        void deveRejeitarTipoLegadoMesmoSeAindaExistirNoBanco() {
            setAuthentication("admin@test.com");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(buildCategoria()));
            when(usuarioRepository.findByEmail("admin@test.com"))
                    .thenReturn(Optional.of(buildUsuario(buildOrganizacao())));
            TipoProduto legado = new TipoProduto();
            legado.setCodigo("OUTRO");
            lenient().when(tipoProdutoRepository.findByCodigoIgnoreCase("OUTRO")).thenReturn(Optional.of(legado));
            ProdutoRequestDTO request = buildRequest();
            request.setTipoProduto("OUTRO");

            assertThrows(DadosInvalidosException.class, () -> produtoService.criar(request));
            verify(produtoRepository, never()).save(any(Produto.class));
        }

        @Test
        @DisplayName("deve criar produto com usuário autenticado e categoria válida")
        void deveCriarProdutoValido() {
            setAuthentication("admin@test.com");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(buildCategoria()));
            when(usuarioRepository.findByEmail("admin@test.com"))
                    .thenReturn(Optional.of(buildUsuario(buildOrganizacao())));
            when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> {
                Produto p = inv.getArgument(0);
                p.setIdProduto(10L);
                if (p.getDataCadastro() == null) p.setDataCadastro(LocalDate.now());
                if (p.getCategoria() == null) p.setCategoria(buildCategoria());
                if (p.getOrganizacao() == null) p.setOrganizacao(buildOrganizacao());
                return p;
            });

            ProdutoResponseDTO result = produtoService.criar(buildRequest());
            assertNotNull(result);
            assertEquals(10L, result.getId());
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando não há autenticação")
        void deveLancarQuandoSemAutenticacao() {
            SecurityContextHolder.clearContext();
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(buildCategoria()));
            assertThrows(DadosInvalidosException.class, () -> produtoService.criar(buildRequest()));
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando auth.getName() retorna null")
        void deveLancarQuandoNomeAutenticacaoNulo() {
            Authentication mockAuth = mock(Authentication.class);
            when(mockAuth.getName()).thenReturn(null);
            SecurityContext ctx = SecurityContextHolder.createEmptyContext();
            ctx.setAuthentication(mockAuth);
            SecurityContextHolder.setContext(ctx);
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(buildCategoria()));
            assertThrows(DadosInvalidosException.class, () -> produtoService.criar(buildRequest()));
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando usuário não está no banco")
        void deveLancarQuandoUsuarioNaoEncontrado() {
            setAuthentication("naoexiste@test.com");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(buildCategoria()));
            when(usuarioRepository.findByEmail("naoexiste@test.com")).thenReturn(Optional.empty());
            assertThrows(DadosInvalidosException.class, () -> produtoService.criar(buildRequest()));
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando usuário não tem organização")
        void deveLancarQuandoOrganizacaoNula() {
            setAuthentication("admin@test.com");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(buildCategoria()));
            when(usuarioRepository.findByEmail("admin@test.com"))
                    .thenReturn(Optional.of(buildUsuario(null)));
            assertThrows(DadosInvalidosException.class, () -> produtoService.criar(buildRequest()));
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando categoria não existe")
        void deveLancarQuandoCategoriaInexistente() {
            when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());
            assertThrows(DadosInvalidosException.class, () -> produtoService.criar(buildRequest()));
        }
    }

    // ============================================================
    // atualizar()
    // ============================================================
    @Nested
    @DisplayName("atualizar()")
    class Atualizar {

        @Test
        void deveRejeitarAlteracaoParaTipoNaoSuportado() {
            when(produtoRepository.findById(5L)).thenReturn(Optional.of(buildProduto(5L)));
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(buildCategoria()));
            ProdutoRequestDTO request = buildRequest();
            request.setTipoProduto("OUTRO");

            assertThrows(DadosInvalidosException.class, () -> produtoService.atualizar(5L, request));
            verify(produtoRepository, never()).save(any(Produto.class));
        }

        @Test
        @DisplayName("deve atualizar produto com dados válidos")
        void deveAtualizarProdutoValido() {
            Produto existente = buildProduto(5L);
            when(produtoRepository.findById(5L)).thenReturn(Optional.of(existente));
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(buildCategoria()));
            when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));
            assertNotNull(produtoService.atualizar(5L, buildRequest()));
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando produto não existe")
        void deveLancarQuandoNaoEncontrado() {
            when(produtoRepository.findById(999L)).thenReturn(Optional.empty());
            assertThrows(RecursoNaoEncontradoException.class,
                    () -> produtoService.atualizar(999L, buildRequest()));
        }

        @Test
        @DisplayName("não deve permitir atualizar produto de outra organização")
        void naoDeveAtualizarProdutoDeOutraOrganizacao() {
            Organizacao outraOrganizacao = new Organizacao();
            outraOrganizacao.setIdOrganizacao(2L);
            Produto produto = buildProduto(5L);
            produto.setOrganizacao(outraOrganizacao);
            setAuthentication("admin@test.com");
            when(usuarioRepository.findByEmail("admin@test.com"))
                    .thenReturn(Optional.of(buildUsuario(buildOrganizacao())));
            when(produtoRepository.findById(5L)).thenReturn(Optional.of(produto));

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> produtoService.atualizar(5L, buildRequest()));
            verify(produtoRepository, never()).save(any(Produto.class));
        }
    }

    // ============================================================
    // remover()
    // ============================================================
    @Nested
    @DisplayName("remover()")
    class Remover {

        @Test
        @DisplayName("deve remover produto existente")
        void deveRemoverProdutoExistente() {
            Produto produto = buildProduto(1L);
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            produtoService.remover(1L);
            assertEquals(0, produto.getStatus());
            verify(produtoRepository).save(produto);
            verify(produtoRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando produto não existe")
        void deveLancarQuandoNaoEncontrado() {
            when(produtoRepository.findById(999L)).thenReturn(Optional.empty());
            assertThrows(RecursoNaoEncontradoException.class, () -> produtoService.remover(999L));
        }

        @Test
        @DisplayName("não deve remover produto de outra organização")
        void naoDeveRemoverProdutoDeOutraOrganizacao() {
            Organizacao outraOrganizacao = new Organizacao();
            outraOrganizacao.setIdOrganizacao(2L);
            Produto produto = buildProduto(5L);
            produto.setOrganizacao(outraOrganizacao);
            setAuthentication("admin@test.com");
            when(usuarioRepository.findByEmail("admin@test.com"))
                    .thenReturn(Optional.of(buildUsuario(buildOrganizacao())));
            when(produtoRepository.findById(5L)).thenReturn(Optional.of(produto));

            assertThrows(RecursoNaoEncontradoException.class, () -> produtoService.remover(5L));
            verify(produtoRepository, never()).save(any(Produto.class));
        }
    }

    // ============================================================
    // buscarPorNome()
    // ============================================================
    @Nested
    @DisplayName("buscarPorNome()")
    class BuscarPorNome {

        @Test
        @DisplayName("deve retornar produtos pelo nome")
        void deveRetornarProdutosEncontrados() {
            when(produtoRepository.findByNomeContainingIgnoreCase("perfume"))
                    .thenReturn(List.of(buildProduto(1L)));
            List<ProdutoResponseDTO> result = produtoService.buscarPorNome("perfume");
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando nome é null")
        void deveLancarQuandoNomeNulo() {
            assertThrows(DadosInvalidosException.class, () -> produtoService.buscarPorNome(null));
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando nome é blank")
        void deveLancarQuandoNomeBranco() {
            assertThrows(DadosInvalidosException.class, () -> produtoService.buscarPorNome("   "));
        }
    }

}
