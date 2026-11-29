package com.perfumaria.service;

import com.perfumaria.dto.decantspreco.DecantsPrecoRequestDTO;
import com.perfumaria.dto.decantspreco.DecantsPrecoResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.model.DecantsPreco;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Produto;
import com.perfumaria.model.TipoProduto;
import com.perfumaria.model.Organizacao;
import com.perfumaria.repository.DecantsPrecoRepository;
import com.perfumaria.repository.ProdutoRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class DecantsPrecoServiceTest {

    @Mock
    private DecantsPrecoRepository decantsPrecoRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private OrganizacaoAutenticadaService organizacaoAutenticadaService;

    @InjectMocks
    private DecantsPrecoService service;

    @Test
    void deveListarPaginadoComFiltroDePerfume() {
        DecantsPreco entity = entity(1L, produto(7L, "Sauvage"));
        when(decantsPrecoRepository.buscarAtivos(eq(7L), eq(null), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity)));

        Page<DecantsPrecoResponseDTO> resultado = service.listar(0, 20, 7L);

        assertEquals(1, resultado.getTotalElements());
        assertEquals(7L, resultado.getContent().get(0).getPerfumeId());
        assertEquals("Sauvage", resultado.getContent().get(0).getPerfumeNome());
    }

    @Test
    void deveValidarLimitesDaPaginacao() {
        assertThrows(DadosInvalidosException.class, () -> service.listar(-1, 20, null));
        assertThrows(DadosInvalidosException.class, () -> service.listar(0, 0, null));
        assertThrows(DadosInvalidosException.class, () -> service.listar(0, 101, null));
    }

    @Test
    void deveCriarDecantParaPerfume() {
        Produto perfume = produto(7L, "Sauvage");
        DecantsPrecoRequestDTO request = request(7L);
        when(produtoRepository.findById(7L)).thenReturn(Optional.of(perfume));
        when(decantsPrecoRepository.findByPerfume_IdProduto(7L)).thenReturn(Optional.empty());
        when(decantsPrecoRepository.save(any(DecantsPreco.class))).thenAnswer(invocation -> {
            DecantsPreco entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        DecantsPrecoResponseDTO resultado = service.criar(request);

        assertEquals(1L, resultado.getId());
        assertEquals(7L, resultado.getPerfumeId());
        assertEquals(new BigDecimal("25.00"), resultado.getPreco2ml());
    }

    @Test
    void deveRejeitarPerfumeDuplicado() {
        Produto perfume = produto(7L, "Sauvage");
        DecantsPreco ativo = new DecantsPreco();
        ativo.setPerfume(perfume);
        when(produtoRepository.findById(7L)).thenReturn(Optional.of(perfume));
        when(decantsPrecoRepository.findByPerfume_IdProduto(7L)).thenReturn(Optional.of(ativo));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.criar(request(7L)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(decantsPrecoRepository, never()).save(any());
    }

    @Test
    void deveReativarDecantRemovidoEmVezDeRetornarConflito() {
        Produto perfume = produto(7L, "Sauvage");
        DecantsPreco removido = new DecantsPreco();
        removido.setId(3L);
        removido.setPerfume(perfume);
        removido.setStatus(0);
        when(produtoRepository.findById(7L)).thenReturn(Optional.of(perfume));
        when(decantsPrecoRepository.findByPerfume_IdProduto(7L)).thenReturn(Optional.of(removido));
        when(decantsPrecoRepository.save(removido)).thenReturn(removido);

        DecantsPrecoResponseDTO resultado = service.criar(request(7L));

        assertEquals(3L, resultado.getId());
        assertEquals(1, resultado.getStatus());
        assertEquals(new BigDecimal("25.00"), resultado.getPreco2ml());
    }

    @Test
    void naoDeveCriarDecantParaOutraOrganizacao() {
        Organizacao daSessao = new Organizacao();
        daSessao.setIdOrganizacao(1L);
        Organizacao deOutro = new Organizacao();
        deOutro.setIdOrganizacao(2L);
        Produto perfume = produto(7L, "Sauvage");
        perfume.setOrganizacao(deOutro);
        when(organizacaoAutenticadaService.obterSeAutenticado()).thenReturn(Optional.of(daSessao));
        when(produtoRepository.findById(7L)).thenReturn(Optional.of(perfume));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.criar(request(7L)));

        verify(decantsPrecoRepository, never()).save(any());
    }

    @Test
    void naoDevePersistirPrecoNegativo() {
        DecantsPrecoRequestDTO request = request(7L);
        request.setPreco2ml(new BigDecimal("-0.01"));

        assertThrows(DadosInvalidosException.class, () -> service.criar(request));

        verifyNoInteractions(decantsPrecoRepository, produtoRepository);
    }

    @Test
    void naoDeveLerAtualizarOuRemoverDecantDeOutraOrganizacao() {
        Organizacao daSessao = new Organizacao();
        daSessao.setIdOrganizacao(1L);
        Organizacao deOutro = new Organizacao();
        deOutro.setIdOrganizacao(2L);
        Produto perfume = produto(7L, "Sauvage");
        perfume.setOrganizacao(deOutro);
        DecantsPreco entity = entity(10L, perfume);
        when(organizacaoAutenticadaService.obterSeAutenticado()).thenReturn(Optional.of(daSessao));
        when(decantsPrecoRepository.findById(10L)).thenReturn(Optional.of(entity));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(10L));
        assertThrows(RecursoNaoEncontradoException.class, () -> service.atualizar(10L, request(7L)));
        assertThrows(RecursoNaoEncontradoException.class, () -> service.remover(10L));

        verify(decantsPrecoRepository, never()).save(any());
    }

    @Test
    void deveBuscarAtualizarERemover() {
        DecantsPreco entity = entity(1L, produto(7L, "Sauvage"));
        Produto novoPerfume = produto(8L, "Bleu");
        when(decantsPrecoRepository.findById(1L)).thenReturn(Optional.of(entity));
        assertEquals("Sauvage", service.buscarPorId(1L).getPerfumeNome());

        when(produtoRepository.findById(8L)).thenReturn(Optional.of(novoPerfume));
        when(decantsPrecoRepository.save(entity)).thenReturn(entity);
        assertEquals(8L, service.atualizar(1L, request(8L)).getPerfumeId());

        service.remover(1L);
        assertEquals(0, entity.getStatus());
        verify(decantsPrecoRepository, never()).deleteById(any());
    }

    @Test
    void deveRetornarNaoEncontrado() {
        when(decantsPrecoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    private Produto produto(Long id, String nome) {
        Produto produto = new Produto();
        produto.setIdProduto(id);
        produto.setNome(nome);
        produto.setStatus(1);
        Categoria categoria = new Categoria();
        categoria.setNome("Perfume");
        produto.setCategoria(categoria);
        TipoProduto tipoProduto = new TipoProduto();
        tipoProduto.setCodigo("PERFUME");
        produto.setTipoProduto(tipoProduto);
        return produto;
    }

    private DecantsPreco entity(Long id, Produto perfume) {
        DecantsPreco entity = new DecantsPreco();
        entity.setId(id);
        entity.setPerfume(perfume);
        entity.setPreco2ml(new BigDecimal("25.00"));
        entity.setPreco3ml(new BigDecimal("35.00"));
        entity.setPreco5ml(new BigDecimal("50.00"));
        entity.setPreco10ml(new BigDecimal("90.00"));
        return entity;
    }

    private DecantsPrecoRequestDTO request(Long perfumeId) {
        DecantsPrecoRequestDTO request = new DecantsPrecoRequestDTO();
        request.setPerfumeId(perfumeId);
        request.setPreco2ml(new BigDecimal("25.00"));
        request.setPreco3ml(new BigDecimal("35.00"));
        request.setPreco5ml(new BigDecimal("50.00"));
        request.setPreco10ml(new BigDecimal("90.00"));
        return request;
    }
}
