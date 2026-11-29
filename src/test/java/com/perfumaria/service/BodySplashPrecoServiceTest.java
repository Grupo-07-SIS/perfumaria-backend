package com.perfumaria.service;

import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoRequestDTO;
import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoResponseDTO;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.model.BodySplashPreco;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Produto;
import com.perfumaria.model.TipoProduto;
import com.perfumaria.model.Organizacao;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
@DisplayName("BodySplashPrecoService - Testes Unitários")
class BodySplashPrecoServiceTest {

    @Mock
    private BodySplashPrecoRepository bodySplashPrecoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private OrganizacaoAutenticadaService organizacaoAutenticadaService;

    @InjectMocks
    private BodySplashPrecoService bodySplashPrecoService;

    // ---------- Helpers ----------
    private Produto buildProduto(Long id, String nome) {
        Produto p = new Produto();
        p.setIdProduto(id);
        p.setNome(nome);
        p.setStatus(1);
        TipoProduto tipoProduto = new TipoProduto();
        tipoProduto.setCodigo("BODY_SPLASH");
        p.setTipoProduto(tipoProduto);
        Categoria categoria = new Categoria();
        categoria.setNome("Body Splash");
        p.setCategoria(categoria);
        return p;
    }

    private BodySplashPreco buildEntity(Long id, Produto produto) {
        BodySplashPreco e = new BodySplashPreco();
        e.setId(id);
        e.setProduto(produto);
        e.setPreco10ml(new BigDecimal("20.00"));
        e.setPreco15ml(new BigDecimal("30.00"));
        e.setPreco20ml(new BigDecimal("40.00"));
        e.setPreco25ml(new BigDecimal("50.00"));
        e.setPreco30ml(new BigDecimal("60.00"));
        return e;
    }

    private BodySplashPrecoRequestDTO buildRequest(Long produtoId) {
        BodySplashPrecoRequestDTO dto = new BodySplashPrecoRequestDTO();
        dto.setProdutoId(produtoId);
        dto.setPreco10ml(new BigDecimal("20.00"));
        dto.setPreco15ml(new BigDecimal("30.00"));
        dto.setPreco20ml(new BigDecimal("40.00"));
        dto.setPreco25ml(new BigDecimal("50.00"));
        dto.setPreco30ml(new BigDecimal("60.00"));
        return dto;
    }

    // ============================================================
    // listar()
    // ============================================================
    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("deve retornar lista de preços de body splash")
        void deveRetornarLista() {
            Produto p1 = buildProduto(1L, "Body Splash Sauvage");
            Produto p2 = buildProduto(2L, "Body Splash Bleu");
                when(bodySplashPrecoRepository.buscarAtivos(eq(null), eq(null), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(buildEntity(1L, p1), buildEntity(2L, p2))));

                Page<BodySplashPrecoResponseDTO> resultado = bodySplashPrecoService.listar(0, 20, null);

            assertAll(
                    () -> assertEquals(2, resultado.getTotalElements()),
                    () -> assertEquals("Body Splash Sauvage", resultado.getContent().get(0).getProdutoNome()),
                    () -> assertEquals(new BigDecimal("20.00"), resultado.getContent().get(0).getPreco10ml())
            );
        }

        @Test
            @DisplayName("deve filtrar por produto")
            void deveFiltrarPorProduto() {
                Produto produto = buildProduto(1L, "Body Splash Sauvage");
                when(bodySplashPrecoRepository.buscarAtivos(eq(1L), eq(null), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(buildEntity(1L, produto))));

                Page<BodySplashPrecoResponseDTO> resultado = bodySplashPrecoService.listar(0, 20, 1L);

                assertEquals("Body Splash Sauvage", resultado.getContent().get(0).getProdutoNome());
            }

            @Test
            @DisplayName("deve rejeitar paginação inválida")
            void deveRejeitarPaginacaoInvalida() {
                assertThrows(com.perfumaria.exception.DadosInvalidosException.class,
                    () -> bodySplashPrecoService.listar(-1, 20, null));
                assertThrows(com.perfumaria.exception.DadosInvalidosException.class,
                    () -> bodySplashPrecoService.listar(0, 101, null));
        }
    }

    // ============================================================
    // buscarPorId()
    // ============================================================
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("deve retornar preço quando encontrado")
        void deveRetornarPreco() {
            Produto p = buildProduto(1L, "Body Splash Sauvage");
            when(bodySplashPrecoRepository.findById(1L)).thenReturn(Optional.of(buildEntity(1L, p)));

            BodySplashPrecoResponseDTO resultado = bodySplashPrecoService.buscarPorId(1L);

            assertAll(
                    () -> assertEquals(1L, resultado.getId()),
                    () -> assertEquals("Body Splash Sauvage", resultado.getProdutoNome())
            );
        }

        @Test
        @DisplayName("deve lançar exceção quando não encontrado")
        void deveLancarExcecao() {
            when(bodySplashPrecoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> bodySplashPrecoService.buscarPorId(99L));
        }
    }

    // ============================================================
    // criar()
    // ============================================================
    @Nested
    @DisplayName("criar()")
    class Criar {

        @Test
        @DisplayName("não deve criar preço para produto de outra organização")
        void naoDeveCriarParaOutraOrganizacao() {
            Organizacao daSessao = new Organizacao();
            daSessao.setIdOrganizacao(1L);
            Organizacao deOutro = new Organizacao();
            deOutro.setIdOrganizacao(2L);
            Produto produto = buildProduto(1L, "Body Splash");
            produto.setOrganizacao(deOutro);
            when(organizacaoAutenticadaService.obterSeAutenticado()).thenReturn(java.util.Optional.of(daSessao));
            when(produtoRepository.findById(1L)).thenReturn(java.util.Optional.of(produto));

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> bodySplashPrecoService.criar(buildRequest(1L)));
            verify(bodySplashPrecoRepository, never()).save(any());
        }

        @Test
        @DisplayName("não deve persistir preço fracionado negativo")
        void naoDeveCriarPrecoNegativo() {
            BodySplashPrecoRequestDTO request = buildRequest(1L);
            request.setPreco10ml(new BigDecimal("-0.01"));

            assertThrows(com.perfumaria.exception.DadosInvalidosException.class,
                    () -> bodySplashPrecoService.criar(request));
            verifyNoInteractions(bodySplashPrecoRepository, produtoRepository);
        }

        @Test
        @DisplayName("não deve ler, atualizar ou remover preço de outra organização")
        void naoDeveAcessarPrecoDeOutraOrganizacao() {
            Organizacao daSessao = new Organizacao();
            daSessao.setIdOrganizacao(1L);
            Organizacao deOutro = new Organizacao();
            deOutro.setIdOrganizacao(2L);
            Produto produto = buildProduto(1L, "Body Splash");
            produto.setOrganizacao(deOutro);
            BodySplashPreco entity = buildEntity(10L, produto);
            when(organizacaoAutenticadaService.obterSeAutenticado()).thenReturn(java.util.Optional.of(daSessao));
            when(bodySplashPrecoRepository.findById(10L)).thenReturn(java.util.Optional.of(entity));

            assertAll(
                    () -> assertThrows(RecursoNaoEncontradoException.class,
                            () -> bodySplashPrecoService.buscarPorId(10L)),
                    () -> assertThrows(RecursoNaoEncontradoException.class,
                            () -> bodySplashPrecoService.atualizar(10L, buildRequest(1L))),
                    () -> assertThrows(RecursoNaoEncontradoException.class,
                            () -> bodySplashPrecoService.remover(10L))
            );
            verify(bodySplashPrecoRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve criar preço com sucesso")
        void deveCriar() {
            Produto p = buildProduto(1L, "Body Splash Sauvage");
            BodySplashPrecoRequestDTO request = buildRequest(1L);

            when(produtoRepository.findById(1L)).thenReturn(Optional.of(p));
            when(bodySplashPrecoRepository.findByProduto_IdProduto(1L)).thenReturn(Optional.empty());
            when(bodySplashPrecoRepository.save(any(BodySplashPreco.class))).thenAnswer(inv -> {
                BodySplashPreco e = inv.getArgument(0);
                e.setId(1L);
                return e;
            });

            BodySplashPrecoResponseDTO resultado = bodySplashPrecoService.criar(request);

            assertAll(
                    () -> assertEquals(1L, resultado.getId()),
                    () -> assertEquals("Body Splash Sauvage", resultado.getProdutoNome()),
                    () -> assertEquals(new BigDecimal("20.00"), resultado.getPreco10ml())
            );
            verify(bodySplashPrecoRepository).save(any(BodySplashPreco.class));
        }

        @Test
        @DisplayName("deve lançar 404 quando produto não encontrado")
        void deveLancar404ProdutoNaoEncontrado() {
            BodySplashPrecoRequestDTO request = buildRequest(99L);
            when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> bodySplashPrecoService.criar(request));
            verify(bodySplashPrecoRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar 409 quando produto já possui body splash")
        void deveLancar409ProdutoDuplicado() {
            Produto p = buildProduto(1L, "Body Splash Sauvage");
            BodySplashPrecoRequestDTO request = buildRequest(1L);

            when(produtoRepository.findById(1L)).thenReturn(Optional.of(p));
            when(bodySplashPrecoRepository.findByProduto_IdProduto(1L)).thenReturn(Optional.of(buildEntity(5L, p)));

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> bodySplashPrecoService.criar(request));
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(bodySplashPrecoRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve reativar preço removido em vez de retornar 409")
        void deveReativarPrecoRemovido() {
            Produto p = buildProduto(1L, "Body Splash Sauvage");
            BodySplashPreco removido = buildEntity(5L, p);
            removido.setStatus(0);
            BodySplashPrecoRequestDTO request = buildRequest(1L);
            request.setPreco10ml(new BigDecimal("11.00"));

            when(produtoRepository.findById(1L)).thenReturn(Optional.of(p));
            when(bodySplashPrecoRepository.findByProduto_IdProduto(1L)).thenReturn(Optional.of(removido));
            when(bodySplashPrecoRepository.save(removido)).thenReturn(removido);

            BodySplashPrecoResponseDTO resultado = bodySplashPrecoService.criar(request);

            assertAll(
                    () -> assertEquals(5L, resultado.getId()),
                    () -> assertEquals(1, resultado.getStatus()),
                    () -> assertEquals(new BigDecimal("11.00"), resultado.getPreco10ml())
            );
        }
    }

    // ============================================================
    // atualizar()
    // ============================================================
    @Nested
    @DisplayName("atualizar()")
    class Atualizar {

        @Test
        @DisplayName("deve atualizar preço com sucesso")
        void deveAtualizar() {
            Produto p = buildProduto(1L, "Body Splash Sauvage");
            BodySplashPreco entity = buildEntity(1L, p);
            BodySplashPrecoRequestDTO request = buildRequest(1L);
            request.setPreco10ml(new BigDecimal("25.00"));

            when(bodySplashPrecoRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(p));
            when(bodySplashPrecoRepository.existsByProduto_IdProdutoAndIdNot(1L, 1L)).thenReturn(false);
            when(bodySplashPrecoRepository.save(any(BodySplashPreco.class))).thenAnswer(inv -> inv.getArgument(0));

            BodySplashPrecoResponseDTO resultado = bodySplashPrecoService.atualizar(1L, request);

            assertEquals(new BigDecimal("25.00"), resultado.getPreco10ml());
            verify(bodySplashPrecoRepository).save(any(BodySplashPreco.class));
        }

        @Test
        @DisplayName("deve lançar 404 quando registro não encontrado")
        void deveLancar404RegistroNaoEncontrado() {
            BodySplashPrecoRequestDTO request = buildRequest(1L);
            when(bodySplashPrecoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> bodySplashPrecoService.atualizar(99L, request));
        }

        @Test
        @DisplayName("deve lançar 404 quando produto não encontrado")
        void deveLancar404ProdutoNaoEncontrado() {
            Produto p = buildProduto(1L, "Body Splash Sauvage");
            BodySplashPreco entity = buildEntity(1L, p);
            BodySplashPrecoRequestDTO request = buildRequest(99L);

            when(bodySplashPrecoRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> bodySplashPrecoService.atualizar(1L, request));
        }

        @Test
        @DisplayName("deve lançar 409 quando outro registro já usa o produto")
        void deveLancar409ProdutoDuplicado() {
            Produto p = buildProduto(2L, "Body Splash Bleu");
            BodySplashPreco entity = buildEntity(1L, buildProduto(1L, "Body Splash Sauvage"));
            BodySplashPrecoRequestDTO request = buildRequest(2L);

            when(bodySplashPrecoRepository.findById(1L)).thenReturn(Optional.of(entity));
            when(produtoRepository.findById(2L)).thenReturn(Optional.of(p));
            when(bodySplashPrecoRepository.existsByProduto_IdProdutoAndIdNot(2L, 1L)).thenReturn(true);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> bodySplashPrecoService.atualizar(1L, request));
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        }
    }

    // ============================================================
    // remover()
    // ============================================================
    @Nested
    @DisplayName("remover()")
    class Remover {

        @Test
        @DisplayName("deve remover registro existente")
        void deveRemover() {
            BodySplashPreco entity = buildEntity(1L, buildProduto(1L, "Body Splash"));
            when(bodySplashPrecoRepository.findById(1L)).thenReturn(Optional.of(entity));

            bodySplashPrecoService.remover(1L);

            assertEquals(0, entity.getStatus());
            verify(bodySplashPrecoRepository).save(entity);
            verify(bodySplashPrecoRepository, never()).deleteById(anyLong());
        }

        @Test
        @DisplayName("deve lançar 404 quando registro não encontrado")
        void deveLancar404() {
            when(bodySplashPrecoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> bodySplashPrecoService.remover(99L));
            verify(bodySplashPrecoRepository, never()).deleteById(anyLong());
        }
    }
}
