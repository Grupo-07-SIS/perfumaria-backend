package com.perfumaria.service;

import com.perfumaria.dto.categoria.CategoriaRequestDTO;
import com.perfumaria.dto.categoria.CategoriaResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.model.Categoria;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.ProdutoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoriaService - Testes Unitários")
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    // ---------- Helpers ----------
    private Categoria buildCategoria(Long id, String nome) {
        Categoria c = new Categoria();
        c.setIdCategoria(id);
        c.setNome(nome);
        return c;
    }

    private CategoriaRequestDTO buildRequest(String nome) {
        CategoriaRequestDTO dto = new CategoriaRequestDTO();
        dto.setNome(nome);
        return dto;
    }

    // ============================================================
    // listar()
    // ============================================================
    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("deve retornar lista de categorias com qtdProdVinculados")
        void deveRetornarListaComContagem() {
            Categoria c1 = buildCategoria(1L, "Masculino");
            Categoria c2 = buildCategoria(2L, "Feminino");
            when(categoriaRepository.findAll()).thenReturn(List.of(c1, c2));
            when(produtoRepository.countByCategoria_IdCategoria(1L)).thenReturn(5);
            when(produtoRepository.countByCategoria_IdCategoria(2L)).thenReturn(3);

            List<CategoriaResponseDTO> resultado = categoriaService.listar();

            assertAll(
                    () -> assertEquals(2, resultado.size()),
                    () -> assertEquals("Masculino", resultado.get(0).getNome()),
                    () -> assertEquals(5, resultado.get(0).getQtdProdVinculados()),
                    () -> assertEquals("Feminino", resultado.get(1).getNome()),
                    () -> assertEquals(3, resultado.get(1).getQtdProdVinculados())
            );
        }

        @Test
        @DisplayName("deve retornar lista vazia quando não há categorias")
        void deveRetornarListaVazia() {
            when(categoriaRepository.findAll()).thenReturn(Collections.emptyList());

            List<CategoriaResponseDTO> resultado = categoriaService.listar();

            assertTrue(resultado.isEmpty());
        }
    }

    // ============================================================
    // buscarPorId()
    // ============================================================
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("deve retornar categoria quando encontrada")
        void deveRetornarCategoria() {
            Categoria c = buildCategoria(1L, "Unissex");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(c));
            when(produtoRepository.countByCategoria_IdCategoria(1L)).thenReturn(7);

            CategoriaResponseDTO resultado = categoriaService.buscarPorId(1L);

            assertAll(
                    () -> assertEquals(1L, resultado.getId()),
                    () -> assertEquals("Unissex", resultado.getNome()),
                    () -> assertEquals(7, resultado.getQtdProdVinculados())
            );
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando não existe")
        void deveLancarQuandoNaoExiste() {
            when(categoriaRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> categoriaService.buscarPorId(999L));
        }
    }

    // ============================================================
    // criar()
    // ============================================================
    @Nested
    @DisplayName("criar()")
    class Criar {

        @Test
        @DisplayName("deve criar categoria e retornar response com id")
        void deveCriarCategoria() {
            CategoriaRequestDTO request = buildRequest("Infantil");
            Categoria salva = buildCategoria(10L, "Infantil");
            when(categoriaRepository.existsByNomeIgnoreCase("Infantil")).thenReturn(false);
            when(categoriaRepository.save(any(Categoria.class))).thenReturn(salva);
            when(produtoRepository.countByCategoria_IdCategoria(10L)).thenReturn(0);

            CategoriaResponseDTO resultado = categoriaService.criar(request);

            assertAll(
                    () -> assertEquals(10L, resultado.getId()),
                    () -> assertEquals("Infantil", resultado.getNome()),
                    () -> assertEquals(0, resultado.getQtdProdVinculados())
            );
            verify(categoriaRepository).save(any(Categoria.class));
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando nome já existe")
        void deveLancarQuandoNomeDuplicado() {
            CategoriaRequestDTO request = buildRequest("Masculino");
            when(categoriaRepository.existsByNomeIgnoreCase("Masculino")).thenReturn(true);

            assertThrows(DadosInvalidosException.class,
                    () -> categoriaService.criar(request));
            verify(categoriaRepository, never()).save(any());
        }
    }

    // ============================================================
    // atualizar()
    // ============================================================
    @Nested
    @DisplayName("atualizar()")
    class Atualizar {

        @Test
        @DisplayName("deve atualizar categoria existente")
        void deveAtualizarCategoria() {
            Categoria existente = buildCategoria(1L, "Masculino");
            CategoriaRequestDTO request = buildRequest("Masculino Premium");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(categoriaRepository.existsByNomeIgnoreCaseAndIdCategoriaNot("Masculino Premium", 1L))
                    .thenReturn(false);
            when(categoriaRepository.save(any(Categoria.class))).thenReturn(existente);
            when(produtoRepository.countByCategoria_IdCategoria(1L)).thenReturn(4);

            CategoriaResponseDTO resultado = categoriaService.atualizar(1L, request);

            assertAll(
                    () -> assertEquals(1L, resultado.getId()),
                    () -> assertEquals("Masculino Premium", resultado.getNome()),
                    () -> assertEquals(4, resultado.getQtdProdVinculados())
            );
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando categoria não existe")
        void deveLancarQuandoNaoExiste() {
            when(categoriaRepository.findById(999L)).thenReturn(Optional.empty());
            CategoriaRequestDTO request = buildRequest("Qualquer");

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> categoriaService.atualizar(999L, request));
            verify(categoriaRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar DadosInvalidosException quando nome duplicado em outra categoria")
        void deveLancarQuandoNomeDuplicadoEmOutra() {
            Categoria existente = buildCategoria(1L, "Feminino");
            CategoriaRequestDTO request = buildRequest("Feminino");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(categoriaRepository.existsByNomeIgnoreCaseAndIdCategoriaNot("Feminino", 1L))
                    .thenReturn(true);

            assertThrows(DadosInvalidosException.class,
                    () -> categoriaService.atualizar(1L, request));
            verify(categoriaRepository, never()).save(any());
        }
    }

    // ============================================================
    // remover()
    // ============================================================
    @Nested
    @DisplayName("remover()")
    class Remover {

        @Test
        @DisplayName("deve remover categoria existente")
        void deveRemoverCategoria() {
            Categoria categoria = buildCategoria(1L, "Masculino");
            Categoria naoVinculado = buildCategoria(10L, "Não vinculado");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.findByNomeIgnoreCase("Não vinculado"))
                    .thenReturn(Optional.of(naoVinculado));

            categoriaService.remover(1L);

            verify(produtoRepository).reassociarCategoria(1L, naoVinculado);
            verify(categoriaRepository).deleteById(1L);
        }

        @Test
        @DisplayName("deve reassociar produtos para categoria não vinculado antes de remover")
        void deveReassociarProdutosAntesDeRemover() {
            Categoria categoria = buildCategoria(1L, "Masculino");
            Categoria naoVinculado = buildCategoria(10L, "Não vinculado");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.findByNomeIgnoreCase("Não vinculado"))
                    .thenReturn(Optional.of(naoVinculado));

            categoriaService.remover(1L);

            verify(produtoRepository).reassociarCategoria(1L, naoVinculado);
            verify(categoriaRepository).deleteById(1L);
        }

        @Test
        @DisplayName("deve criar categoria não vinculado quando ainda não existir")
        void deveCriarCategoriaNaoVinculado() {
            Categoria categoria = buildCategoria(1L, "Masculino");
            Categoria naoVinculado = buildCategoria(10L, "Não vinculado");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.findByNomeIgnoreCase("Não vinculado")).thenReturn(Optional.empty());
            when(categoriaRepository.save(any(Categoria.class))).thenReturn(naoVinculado);

            categoriaService.remover(1L);

            verify(categoriaRepository).save(any(Categoria.class));
            verify(produtoRepository).reassociarCategoria(1L, naoVinculado);
            verify(categoriaRepository).deleteById(1L);
        }

        @Test
        @DisplayName("deve substituir a própria categoria não vinculado antes de removê-la")
        void deveSubstituirCategoriaNaoVinculado() {
            Categoria categoria = buildCategoria(1L, "Não vinculado");
            Categoria substituta = buildCategoria(10L, "Não vinculado");
            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
            when(categoriaRepository.findByNomeIgnoreCase("Não vinculado"))
                    .thenReturn(Optional.of(categoria));
            when(categoriaRepository.save(any(Categoria.class))).thenReturn(substituta);

            categoriaService.remover(1L);

            verify(categoriaRepository).saveAndFlush(categoria);
            verify(produtoRepository).reassociarCategoria(1L, substituta);
            verify(categoriaRepository).deleteById(1L);
        }

        @Test
        @DisplayName("deve lançar RecursoNaoEncontradoException quando não existe")
        void deveLancarQuandoNaoExiste() {
            when(categoriaRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> categoriaService.remover(999L));
            verify(categoriaRepository, never()).deleteById(any());
        }
    }
}
