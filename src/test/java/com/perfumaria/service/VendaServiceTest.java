package com.perfumaria.service;

import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.venda.ItemVendaRequestDTO;
import com.perfumaria.dto.venda.VendaPatchRequestDTO;
import com.perfumaria.dto.venda.VendaRequestDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.VendaMapper;
import com.perfumaria.model.BodySplashPreco;
import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Cliente;
import com.perfumaria.model.DecantsPreco;
import com.perfumaria.model.ItensVenda;
import com.perfumaria.model.Medida;
import com.perfumaria.model.Produto;
import com.perfumaria.model.StatusVenda;
import com.perfumaria.model.TipoDesconto;
import com.perfumaria.model.TipoItemVenda;
import com.perfumaria.model.TipoVenda;
import com.perfumaria.model.Venda;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.DecantsPrecoRepository;
import com.perfumaria.repository.ItensVendaRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.VendaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VendaService - Testes Unitários")
class VendaServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ItensVendaRepository itensVendaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private DecantsPrecoRepository decantsPrecoRepository;

    @Mock
    private BodySplashPrecoRepository bodySplashPrecoRepository;

    @InjectMocks
    private VendaService vendaService;

    @BeforeEach
    void configurarReservaDeEstoque() {
        lenient().when(produtoRepository.reservarEstoque(anyLong(), anyInt())).thenReturn(1);
        lenient().when(vendaRepository.findByIdForUpdate(anyLong()))
                .thenAnswer(invocation -> vendaRepository.findById(invocation.getArgument(0)));
    }

    // ---------- Helpers ----------
    private Cliente buildCliente(Long id, String nome) {
        Cliente c = new Cliente();
        c.setIdCliente(id);
        c.setNome(nome);
        return c;
    }

    private Produto buildProduto(Long id, String nome, Double precoVenda) {
        Produto p = new Produto();
        p.setIdProduto(id);
        p.setNome(nome);
        p.setPrecoVenda(precoVenda);
        p.setPrecoPago(100.0);
        p.setVolume(100.0);
        p.setMedida(Medida.ML);
        p.setStatus(1);
        return p;
    }

    private Produto buildProdutoComCategoria(Long id, String nome, Double precoVenda, String categoriaNome) {
        Produto p = buildProduto(id, nome, precoVenda);
        Categoria categoria = new Categoria();
        categoria.setNome(categoriaNome);
        p.setCategoria(categoria);
        com.perfumaria.model.TipoProduto tipo = new com.perfumaria.model.TipoProduto();
        tipo.setCodigo("Perfume".equals(categoriaNome) ? "PERFUME" : "Body Splash".equals(categoriaNome) ? "BODY_SPLASH" : "OUTRO");
        p.setTipoProduto(tipo);
        return p;
    }

    private Venda buildVenda(Long id, Cliente cliente, LocalDate data, Double valorTotal) {
        Venda v = new Venda();
        v.setIdVenda(id);
        v.setCliente(cliente);
        v.setDataHoraVenda(data.atStartOfDay());
        v.setValorTotal(valorTotal);
        v.setTipoVenda(TipoVenda.PRESENCIAL);
        v.setStatus(StatusVenda.FINALIZADA);
        return v;
    }

    private ItensVenda buildItem(Long id, Produto produto, Venda venda, Integer qtd, Double precoTotal) {
        ItensVenda item = new ItensVenda();
        item.setIdItensVenda(id);
        item.setProduto(produto);
        item.setVenda(venda);
        item.setQuantidade(qtd);
        item.setPrecoTotal(precoTotal);
        return item;
    }

    private VendaRequestDTO buildVendaRequest(Long clienteId, List<ItemVendaRequestDTO> itens) {
        VendaRequestDTO dto = new VendaRequestDTO();
        dto.setClienteId(clienteId);
        dto.setItens(itens);
        dto.setForma("PIX");
        dto.setTipoVenda(TipoVenda.PRESENCIAL);
        dto.setTipoDesconto(TipoDesconto.VALOR);
        return dto;
    }

    private ItemVendaRequestDTO buildItemRequest(Long produtoId, Integer quantidade) {
        ItemVendaRequestDTO dto = new ItemVendaRequestDTO();
        dto.setProdutoId(produtoId);
        dto.setQuantidade(quantidade);
        return dto;
    }

    // ============================================================
    // listar()
    // ============================================================
    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("deve retornar produtos de cada venda e lista vazia quando nao ha itens")
        void deveRetornarListaComItens() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Venda v1 = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 599.90);
            Venda v2 = buildVenda(2L, cliente, LocalDate.of(2026, 3, 15), 699.90);
                when(vendaRepository.findAll(nullable(Specification.class), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(v1, v2)));
            Produto produto = buildProduto(1L, "Sauvage", 599.90);
            when(itensVendaRepository.findByVendaIn(List.of(v1, v2)))
                    .thenReturn(List.of(buildItem(1L, produto, v1, 2, 1199.80)));

                Page<VendaResponseDTO> resultado = vendaService.listar(0, 20, null, null, null, null, null);

            assertAll(
                    () -> assertEquals(2, resultado.getTotalElements()),
                    () -> assertEquals("Maria Silva", resultado.getContent().get(0).getClienteNome()),
                        () -> assertEquals(1, resultado.getContent().get(0).getItens().size()),
                        () -> assertEquals("Sauvage", resultado.getContent().get(0).getItens().get(0).getProdutoNome()),
                        () -> assertEquals(2, resultado.getContent().get(0).getItens().get(0).getQuantidade()),
                        () -> assertTrue(resultado.getContent().get(1).getItens().isEmpty())
            );
                    verify(itensVendaRepository).findByVendaIn(List.of(v1, v2));
        }

        @Test
        @DisplayName("deve retornar lista vazia quando não há vendas")
        void deveRetornarListaVazia() {
                when(vendaRepository.findAll(nullable(Specification.class), any(Pageable.class)))
                    .thenReturn(Page.empty());

                Page<VendaResponseDTO> resultado = vendaService.listar(0, 20, null, null, null, null, null);

            assertTrue(resultado.isEmpty());
            verifyNoInteractions(itensVendaRepository);
        }

            @Test
            @DisplayName("deve rejeitar filtros de finalizada e cancelada simultaneamente")
            void deveRejeitarStatusConflitantes() {
                assertThrows(DadosInvalidosException.class,
                    () -> vendaService.listar(0, 20, null, true, true, null, null));

                verify(vendaRepository, never()).findAll(nullable(Specification.class), any(Pageable.class));
            }

            @Test
            @DisplayName("deve rejeitar paginação fora dos limites")
            void deveRejeitarPaginacaoInvalida() {
                assertAll(
                    () -> assertThrows(DadosInvalidosException.class,
                        () -> vendaService.listar(-1, 20, null, null, null, null, null)),
                    () -> assertThrows(DadosInvalidosException.class,
                        () -> vendaService.listar(0, 101, null, null, null, null, null))
                );
            }
    }

    // ============================================================
    // buscarPorId()
    // ============================================================
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("deve retornar venda com itens quando encontrada")
        void deveRetornarVendaComItens() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Produto produto = buildProduto(1L, "Sauvage", 599.90);
            Venda venda = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 599.90);
            ItensVenda item = buildItem(1L, produto, venda, 1, 599.90);

            when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
            when(itensVendaRepository.findByVenda(venda)).thenReturn(List.of(item));

            VendaResponseDTO resultado = vendaService.buscarPorId(1L);

            assertAll(
                    () -> assertEquals(1L, resultado.getId()),
                    () -> assertEquals("Maria Silva", resultado.getClienteNome()),
                    () -> assertNotNull(resultado.getItens()),
                    () -> assertEquals(1, resultado.getItens().size()),
                    () -> assertEquals("Sauvage", resultado.getItens().get(0).getProdutoNome()),
                    () -> assertEquals(599.90, resultado.getItens().get(0).getValorTotal())
            );
        }

        @Test
        @DisplayName("deve lançar exceção quando venda não encontrada")
        void deveLancarExcecaoQuandoNaoEncontrada() {
            when(vendaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> vendaService.buscarPorId(99L));
        }
    }

    // ============================================================
    // criar()
    // ============================================================
    @Nested
    @DisplayName("criar()")
    class Criar {

        @Test
        @DisplayName("deve rejeitar a soma de itens quando excede o estoque do mesmo produto")
        void deveRejeitarItensAgrupadosQueExcedemEstoque() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Produto produto = buildProduto(1L, "Sauvage", 599.90);
            produto.setEstoqueAtual(10);
            VendaRequestDTO request = buildVendaRequest(1L, List.of(
                    buildItemRequest(1L, 6),
                    buildItemRequest(1L, 6)
            ));

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

            assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));
            verify(vendaRepository, never()).save(any(Venda.class));
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(doubles = {0.0, 12.50})
        void deveSalvarFreteOnlineESomarAposDesconto(Double frete) {
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 2)));
            request.setTipoVenda(TipoVenda.ONLINE);
            request.setCanalVendaOnline(CanalVendaOnline.SITE);
            request.setFrete(frete);
            request.setDesconto(10.0);
            request.setTipoDesconto(TipoDesconto.PERCENTUAL);
            double freteEsperado = frete == null ? 0.0 : frete;
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(buildCliente(1L, "Maria")));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(buildProduto(1L, "Perfume", 45.0)));
            when(vendaRepository.save(any(Venda.class))).thenAnswer(invocation -> {
                Venda venda = invocation.getArgument(0);
                VendaResponseDTO response = VendaMapper.toResponse(venda);
                assertEquals(freteEsperado, venda.getValorFrete());
                assertEquals(freteEsperado, response.getFrete());
                assertEquals(90.0, response.getSubtotal());
                assertEquals(81.0 + freteEsperado, response.getValorFinal(), 0.001);
                return venda;
            });

            vendaService.criar(request);

            verify(vendaRepository).save(any(Venda.class));
        }

        @ParameterizedTest
        @ValueSource(doubles = {-1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
        void deveRejeitarFreteInvalidoSemPersistir(double frete) {
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            request.setTipoVenda(TipoVenda.ONLINE);
            request.setCanalVendaOnline(CanalVendaOnline.WHATSAPP);
            request.setFrete(frete);

            assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));

            verifyNoInteractions(vendaRepository, itensVendaRepository);
        }

        @Test
        void deveRejeitarFretePositivoEmVendaPresencial() {
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            request.setFrete(12.50);

            assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));

            verifyNoInteractions(vendaRepository, itensVendaRepository);
        }

        @Test
        void deveRejeitarDescontoMaiorQueSubtotal() {
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            request.setDesconto(46.0);
            request.setTipoDesconto(TipoDesconto.VALOR);
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(buildCliente(1L, "Maria")));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(buildProduto(1L, "Perfume", 45.0)));

            assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));

            verify(vendaRepository, never()).save(any(Venda.class));
        }

        @Test
        void deveRejeitarDescontoPercentualAcimaDeCem() {
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            request.setDesconto(100.01);
            request.setTipoDesconto(TipoDesconto.PERCENTUAL);
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(buildCliente(1L, "Maria")));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(buildProduto(1L, "Perfume", 45.0)));

            assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));

            verify(vendaRepository, never()).save(any(Venda.class));
        }

        @Test
        void deveRejeitarProdutoSemCustoDeCompra() {
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            Produto produto = buildProduto(1L, "Perfume", 45.0);
            produto.setPrecoPago(null);
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(buildCliente(1L, "Maria")));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

            assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));

            verify(vendaRepository, never()).save(any(Venda.class));
        }

        @Test
        @DisplayName("não deve registrar venda com preço unitário negativo")
        void deveRejeitarPrecoUnitarioNegativo() {
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(buildCliente(1L, "Maria")));
            when(produtoRepository.findById(1L))
                    .thenReturn(Optional.of(buildProduto(1L, "Produto inválido", -0.01)));

            assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));
            verify(vendaRepository, never()).save(any(Venda.class));
        }

        @Test
        @DisplayName("deve criar venda com itens calculando precoTotal = precoVenda * quantidade")
        void deveCriarVendaComItens() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Produto produto = buildProduto(1L, "Sauvage", 599.90);
            ItemVendaRequestDTO itemReq = buildItemRequest(1L, 2);
            VendaRequestDTO request = buildVendaRequest(1L, List.of(itemReq));

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> {
                Venda v = inv.getArgument(0);
                v.setIdVenda(1L);
                return v;
            });

            vendaService.criar(request);

            verify(vendaRepository).save(argThat(venda ->
                    venda.getTipoVenda() == TipoVenda.PRESENCIAL
                            && venda.getCanalVendaOnline() == null
                            && venda.getTipoDesconto() == TipoDesconto.VALOR
                            && venda.getStatus() == StatusVenda.FINALIZADA));
            verify(itensVendaRepository).save(any(ItensVenda.class));
        }

        @Test
        @DisplayName("deve exigir canal para venda online")
        void deveExigirCanalParaVendaOnline() {
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            request.setTipoVenda(TipoVenda.ONLINE);

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(buildCliente(1L, "Maria Silva")));

            assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));
            verify(vendaRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve limpar canal informado em venda presencial")
        void deveLimparCanalEmVendaPresencial() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Produto produto = buildProduto(1L, "Sauvage", 599.90);
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            request.setCanalVendaOnline(CanalVendaOnline.WHATSAPP);

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            when(vendaRepository.save(any(Venda.class))).thenAnswer(invocation -> invocation.getArgument(0));

            vendaService.criar(request);

            verify(vendaRepository).save(argThat(venda -> venda.getCanalVendaOnline() == null));
        }

        @Test
        @DisplayName("deve manter canal em venda online")
        void deveManterCanalEmVendaOnline() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Produto produto = buildProduto(1L, "Sauvage", 599.90);
            VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1L, 1)));
            request.setTipoVenda(TipoVenda.ONLINE);
            request.setCanalVendaOnline(CanalVendaOnline.SITE);

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
            when(vendaRepository.save(any(Venda.class))).thenAnswer(invocation -> invocation.getArgument(0));

            vendaService.criar(request);

            verify(vendaRepository).save(argThat(venda -> venda.getCanalVendaOnline() == CanalVendaOnline.SITE));
        }

        @Test
        @DisplayName("deve calcular valorTotal como soma dos precoTotal dos itens")
        void deveCalcularValorTotal() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Produto p1 = buildProduto(1L, "Sauvage", 599.90);
            Produto p2 = buildProduto(2L, "Bleu de Chanel", 699.90);
            ItemVendaRequestDTO item1 = buildItemRequest(1L, 1);
            ItemVendaRequestDTO item2 = buildItemRequest(2L, 2);
            VendaRequestDTO request = buildVendaRequest(1L, List.of(item1, item2));

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
            when(produtoRepository.findById(1L)).thenReturn(Optional.of(p1));
            when(produtoRepository.findById(2L)).thenReturn(Optional.of(p2));
            when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> {
                Venda v = inv.getArgument(0);
                v.setIdVenda(1L);
                // valorTotal = 599.90*1 + 699.90*2 = 1999.70
                assertEquals(1999.70, v.getValorTotal(), 0.01);
                return v;
            });

            vendaService.criar(request);

            verify(vendaRepository).save(any(Venda.class));
        }

        @Test
        @DisplayName("deve lançar exceção quando cliente não encontrado")
        void deveLancarExcecaoClienteNaoEncontrado() {
            ItemVendaRequestDTO itemReq = buildItemRequest(1L, 1);
            VendaRequestDTO request = buildVendaRequest(99L, List.of(itemReq));

            when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> vendaService.criar(request));
            verify(vendaRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar exceção quando produto não encontrado")
        void deveLancarExcecaoProdutoNaoEncontrado() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            ItemVendaRequestDTO itemReq = buildItemRequest(99L, 1);
            VendaRequestDTO request = buildVendaRequest(1L, List.of(itemReq));

            when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
            when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> vendaService.criar(request));
            verify(vendaRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar exceção quando lista de itens está vazia")
        void deveLancarExcecaoItensVazio() {
            VendaRequestDTO request = buildVendaRequest(1L, Collections.emptyList());

            assertThrows(DadosInvalidosException.class,
                    () -> vendaService.criar(request));
            verify(vendaRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar exceção quando lista de itens é null")
        void deveLancarExcecaoItensNull() {
            VendaRequestDTO request = buildVendaRequest(1L, null);
            request.setItens(null);

            assertThrows(DadosInvalidosException.class,
                    () -> vendaService.criar(request));
            verify(vendaRepository, never()).save(any());
        }
    }

    // ============================================================
    // atualizar()
    // ============================================================
    @Nested
    @DisplayName("atualizar()")
    class Atualizar {

        @Test
        @DisplayName("PATCH recalcula subtotal, desconto e valor total a partir dos itens")
        void patchRecalculaInvariantesFinanceiras() {
            Cliente cliente = buildCliente(1L, "Maria");
            Venda venda = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 999.0);
            venda.setTipoVenda(TipoVenda.ONLINE);
            venda.setCanalVendaOnline(CanalVendaOnline.SITE);
            venda.setValorFrete(5.0);
            venda.setDesconto(0.0);
            venda.setTipoDesconto(TipoDesconto.VALOR);
            VendaPatchRequestDTO patch = new VendaPatchRequestDTO();
            patch.setDesconto(15.0);

            when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
            when(itensVendaRepository.findByVenda(venda)).thenReturn(List.of(
                    buildItem(1L, buildProduto(1L, "A", 70.0), venda, 1, 70.0),
                    buildItem(2L, buildProduto(2L, "B", 30.0), venda, 1, 30.0)));
            when(vendaRepository.save(any(Venda.class))).thenAnswer(invocation -> invocation.getArgument(0));

            VendaResponseDTO resultado = vendaService.atualizar(1L, patch);

            assertAll(
                    () -> assertEquals(100.0, venda.getSubtotal()),
                    () -> assertEquals(15.0, venda.getDesconto()),
                    () -> assertEquals(100.0, venda.getValorTotal()),
                    () -> assertEquals(90.0, resultado.getValorFinal()),
                    () -> assertEquals(5.0, venda.getValorFrete())
            );
        }

        @Test
        @DisplayName("deve atualizar status da venda")
        void deveAtualizarStatus() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Venda venda = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 599.90);
            VendaPatchRequestDTO patch = new VendaPatchRequestDTO();
            patch.setStatus(StatusVenda.FINALIZADA);

            when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
            when(vendaRepository.save(any(Venda.class))).thenReturn(venda);
            when(itensVendaRepository.findByVenda(venda)).thenReturn(Collections.emptyList());

            VendaResponseDTO resultado = vendaService.atualizar(1L, patch);

            assertEquals(StatusVenda.FINALIZADA, resultado.getStatus());
            verify(vendaRepository).save(any(Venda.class));
        }

        @Test
        @DisplayName("deve salvar rastreio e finalizar venda pendente via WhatsApp")
        void deveSalvarRastreioEFinalizarVendaWhatsApp() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Venda venda = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 599.90);
            venda.setTipoVenda(TipoVenda.ONLINE);
            venda.setCanalVendaOnline(CanalVendaOnline.WHATSAPP);
            VendaPatchRequestDTO patch = new VendaPatchRequestDTO();
            patch.setCodigoRastreio(" BR123456789XX ");
            patch.setStatus(StatusVenda.FINALIZADA);

            when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
            when(vendaRepository.save(any(Venda.class))).thenReturn(venda);
            when(itensVendaRepository.findByVenda(venda)).thenReturn(Collections.emptyList());

            VendaResponseDTO resultado = vendaService.atualizar(1L, patch);

            assertAll(
                    () -> assertEquals("BR123456789XX", venda.getCodigoRastreio()),
                    () -> assertEquals("BR123456789XX", resultado.getCodigoRastreio()),
                    () -> assertEquals(StatusVenda.FINALIZADA, resultado.getStatus())
            );
        }

        @Test
        @DisplayName("nao deve aceitar rastreio fora do canal WhatsApp")
        void naoDeveAceitarRastreioForaDoWhatsApp() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Venda venda = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 599.90);
            venda.setTipoVenda(TipoVenda.ONLINE);
            venda.setCanalVendaOnline(CanalVendaOnline.SITE);
            VendaPatchRequestDTO patch = new VendaPatchRequestDTO();
            patch.setCodigoRastreio("BR123456789XX");

            when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));

            assertThrows(DadosInvalidosException.class, () -> vendaService.atualizar(1L, patch));
            verify(vendaRepository, never()).save(any(Venda.class));
        }

        @Test
        @DisplayName("nao deve aceitar rastreio enquanto a venda permanecer pendente")
        void naoDeveAceitarRastreioEnquantoPendente() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Venda venda = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 599.90);
            venda.setTipoVenda(TipoVenda.ONLINE);
            venda.setCanalVendaOnline(CanalVendaOnline.WHATSAPP);
            venda.setStatus(StatusVenda.PENDENTE);
            VendaPatchRequestDTO patch = new VendaPatchRequestDTO();
            patch.setCodigoRastreio("BR123456789XX");

            when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));

            assertThrows(DadosInvalidosException.class, () -> vendaService.atualizar(1L, patch));
            verify(vendaRepository, never()).save(any(Venda.class));
        }

        @Test
        @DisplayName("deve atualizar tipoPagamento da venda")
        void deveAtualizarTipoPagamento() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Venda venda = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 599.90);
            VendaPatchRequestDTO patch = new VendaPatchRequestDTO();
            patch.setTipoPagamento("CARTAO");

            when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));
            when(vendaRepository.save(any(Venda.class))).thenReturn(venda);
            when(itensVendaRepository.findByVenda(venda)).thenReturn(Collections.emptyList());

            VendaResponseDTO resultado = vendaService.atualizar(1L, patch);

            assertNotNull(resultado);
            verify(vendaRepository).save(any(Venda.class));
        }

        @Test
        @DisplayName("deve lançar exceção quando venda não encontrada")
        void deveLancarExcecaoQuandoNaoEncontrada() {
            VendaPatchRequestDTO patch = new VendaPatchRequestDTO();
            patch.setStatus(StatusVenda.FINALIZADA);

            when(vendaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> vendaService.atualizar(99L, patch));
        }
    }

    // ============================================================
    // remover()
    // ============================================================
    @Nested
    @DisplayName("remover()")
    class Remover {

        @Test
        @DisplayName("deve remover venda existente")
        void deveRemoverVenda() {
            Venda venda = new Venda();
            venda.setIdVenda(1L);
            when(vendaRepository.findById(1L)).thenReturn(Optional.of(venda));

            vendaService.remover(1L);

            verify(vendaRepository).delete(venda);
        }

        @Test
        @DisplayName("deve lançar exceção quando venda não encontrada")
        void deveLancarExcecaoQuandoNaoEncontrada() {
            when(vendaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(RecursoNaoEncontradoException.class,
                    () -> vendaService.remover(99L));
            verify(vendaRepository, never()).delete(any(Venda.class));
        }
    }

    // ============================================================
    // buscarPorCliente()
    // ============================================================
    @Nested
    @DisplayName("buscarPorCliente()")
    class BuscarPorCliente {

        @Test
        @DisplayName("deve retornar vendas do cliente pelo nome")
        void deveRetornarVendasDoCliente() {
            Cliente cliente = buildCliente(1L, "Maria Silva");
            Venda v1 = buildVenda(1L, cliente, LocalDate.of(2026, 3, 1), 599.90);
            Venda v2 = buildVenda(2L, cliente, LocalDate.of(2026, 3, 15), 699.90);
            when(vendaRepository.findByClienteNomeContainingIgnoreCase("Maria")).thenReturn(List.of(v1, v2));
                when(itensVendaRepository.findByVendaIn(List.of(v1, v2))).thenReturn(List.of(
                    buildItem(1L, buildProduto(1L, "Sauvage", 599.90), v1, 1, 599.90),
                    buildItem(2L, buildProduto(2L, "Bleu de Chanel", 699.90), v2, 1, 699.90)));

            List<VendaResponseDTO> resultado = vendaService.buscarPorCliente("Maria");

            assertAll(
                    () -> assertEquals(2, resultado.size()),
                    () -> assertEquals("Maria Silva", resultado.get(0).getClienteNome()),
                    () -> assertEquals("Sauvage", resultado.get(0).getItens().get(0).getProdutoNome()),
                    () -> assertEquals("Bleu de Chanel", resultado.get(1).getItens().get(0).getProdutoNome())
            );
        }

        @Test
        @DisplayName("deve retornar lista vazia quando nenhuma venda encontrada")
        void deveRetornarListaVazia() {
            when(vendaRepository.findByClienteNomeContainingIgnoreCase("Inexistente"))
                    .thenReturn(Collections.emptyList());

            List<VendaResponseDTO> resultado = vendaService.buscarPorCliente("Inexistente");

            assertTrue(resultado.isEmpty());
        }
    }

    @Test
    @DisplayName("deve registrar decant virtual com o preco da volumetria correta")
    void deveRegistrarDecantVirtual() {
        Cliente cliente = buildCliente(1L, "Maria Silva");
        Produto perfume = buildProdutoComCategoria(1L, "Sauvage", 599.90, "Perfume");
        perfume.getCategoria().setNome("Amadeirado");
        perfume.setEstoqueAtual(10);
        DecantsPreco decant = new DecantsPreco();
        decant.setPerfume(perfume);
        decant.setPreco2ml(BigDecimal.valueOf(49.90));
        decant.setPreco3ml(BigDecimal.valueOf(69.90));
        decant.setPreco5ml(BigDecimal.valueOf(89.90));
        decant.setPreco10ml(BigDecimal.valueOf(119.90));

        VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1002L, 1)));

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(produtoRepository.findById(1002L)).thenReturn(Optional.empty());
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(perfume));
        when(decantsPrecoRepository.findByPerfume_IdProduto(eq(1L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(decant)));
        when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> {
            Venda venda = inv.getArgument(0);
            assertEquals(49.90, venda.getValorTotal(), 0.01);
            return venda;
        });

        vendaService.criar(request);

        verify(itensVendaRepository).save(argThat(item ->
                item.getTipoItem() == TipoItemVenda.DECANT
                        && item.getVolumeMl() == 2
                        && item.getNomeItem().contains("Decant")
                        && item.getValorUnitario() == 49.90));
    }

    @Test
    @DisplayName("volume explicito identifica fracionado mesmo quando o ID virtual pertence a outro produto")
    void deveRegistrarFracionadoComIdBaseEVolumeExplicitos() {
        Cliente cliente = buildCliente(1L, "Maria Silva");
        Produto perfume = buildProdutoComCategoria(1L, "Sauvage", 599.90, "Perfume");
        Produto outroProduto = buildProduto(1002L, "Outro", 100.0);
        DecantsPreco decant = new DecantsPreco();
        decant.setPerfume(perfume);
        decant.setPreco2ml(BigDecimal.valueOf(49.90));
        ItemVendaRequestDTO item = buildItemRequest(1L, 1);
        item.setVolumeMl(2);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(perfume));
        when(decantsPrecoRepository.findByPerfume_IdProduto(eq(1L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(decant)));
        when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));

        vendaService.criar(buildVendaRequest(1L, List.of(item)));

        verify(produtoRepository, never()).findById(outroProduto.getIdProduto());
        verify(itensVendaRepository).save(argThat(saved ->
                saved.getProduto().getIdProduto().equals(1L)
                        && saved.getTipoItem() == TipoItemVenda.DECANT
                        && saved.getVolumeMl() == 2 && saved.getValorUnitario() == 49.90));
    }

    @Test
    @DisplayName("deve registrar body splash virtual com o preco da volumetria correta")
    void deveRegistrarBodySplashVirtual() {
        Cliente cliente = buildCliente(1L, "Maria Silva");
        Produto bodySplash = buildProdutoComCategoria(4L, "Sauvage", 299.90, "Body Splash");
        bodySplash.getCategoria().setNome("Floral");
        BodySplashPreco preco = new BodySplashPreco();
        preco.setProduto(bodySplash);
        preco.setPreco10ml(BigDecimal.valueOf(69.90));
        preco.setPreco15ml(BigDecimal.valueOf(89.90));
        preco.setPreco20ml(BigDecimal.valueOf(119.90));
        preco.setPreco25ml(BigDecimal.valueOf(149.90));
        preco.setPreco30ml(BigDecimal.valueOf(179.90));

        VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(4010L, 1)));

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(produtoRepository.findById(4010L)).thenReturn(Optional.empty());
        when(produtoRepository.findById(4L)).thenReturn(Optional.of(bodySplash));
        when(bodySplashPrecoRepository.findByProduto_IdProduto(eq(4L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(preco)));
        when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));

        vendaService.criar(request);

        verify(itensVendaRepository).save(argThat(item ->
                item.getTipoItem() == TipoItemVenda.BODY_SPLASH_FRACIONADO
                        && item.getVolumeMl() == 10
                        && item.getValorUnitario() == 69.90));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "OUTRO", "CREME"})
    @DisplayName("categoria Perfume nao substitui tipo valido na venda fracionada")
    void deveRejeitarFracionadoSemTipoCompativelMesmoComCategoriaPerfume(String codigo) {
        Cliente cliente = buildCliente(1L, "Maria Silva");
        Produto produto = buildProdutoComCategoria(1L, "Sauvage", 599.90, "Perfume");
        if (codigo == null) {
            produto.setTipoProduto(null);
        } else {
            produto.getTipoProduto().setCodigo(codigo);
        }
        VendaRequestDTO request = buildVendaRequest(1L, List.of(buildItemRequest(1002L, 1)));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(produtoRepository.findById(1002L)).thenReturn(Optional.empty());
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        assertThrows(DadosInvalidosException.class, () -> vendaService.criar(request));

        verify(vendaRepository, never()).save(any(Venda.class));
        verify(itensVendaRepository, never()).save(any(ItensVenda.class));
        verify(produtoRepository, never()).reservarEstoque(anyLong(), anyInt());
    }

    // ============================================================
    // buscarItensParaVenda()
    // ============================================================
    @Nested
    @DisplayName("buscarItensParaVenda()")
    class BuscarItensParaVenda {

        @Test
        @DisplayName("deve retornar produtos pelo nome")
        void deveRetornarProdutos() {
            Produto p = buildProduto(1L, "Sauvage", 599.90);
            when(produtoRepository.buscarAtivosParaVenda(null, "Sauvage")).thenReturn(List.of(p));

            List<ProdutoResponseDTO> resultado = vendaService.buscarItensParaVenda("Sauvage");

            assertAll(
                    () -> assertEquals(1, resultado.size()),
                    () -> assertEquals("Sauvage", resultado.get(0).getNome())
            );
        }

        @Test
        void deveInformarProdutoBaseTipoEVolumeParaFracionados() {
            Produto perfume = buildProdutoComCategoria(1L, "Sauvage", 599.90, "Perfume");
            perfume.getCategoria().setNome("Amadeirados");
            Produto body = buildProdutoComCategoria(2L, "Sauvage", 299.90, "Body Splash");
            DecantsPreco decant = new DecantsPreco();
            decant.setPerfume(perfume);
            decant.setPreco2ml(BigDecimal.valueOf(49.90));
            BodySplashPreco preco = new BodySplashPreco();
            preco.setProduto(body);
            preco.setPreco10ml(BigDecimal.valueOf(29.90));
            when(produtoRepository.buscarAtivosParaVenda(null, "Sauvage")).thenReturn(List.of(perfume, body));
            when(decantsPrecoRepository.buscarAtivosParaVenda(null, "Sauvage")).thenReturn(List.of(decant));
            when(bodySplashPrecoRepository.buscarAtivosParaVenda(null, "Sauvage")).thenReturn(List.of(preco));

            List<ProdutoResponseDTO> items = vendaService.buscarItensParaVenda("Sauvage");
            ProdutoResponseDTO fracaoPerfume = items.stream().filter(item -> Integer.valueOf(2).equals(item.getVolumeMl())).findFirst().orElseThrow();
            ProdutoResponseDTO fracaoBody = items.stream().filter(item -> Integer.valueOf(10).equals(item.getVolumeMl())).findFirst().orElseThrow();
            assertEquals(1L, fracaoPerfume.getProdutoBaseId());
            assertEquals("PERFUME", fracaoPerfume.getTipoProduto());
            assertEquals(2L, fracaoBody.getProdutoBaseId());
            assertEquals("BODY_SPLASH", fracaoBody.getTipoProduto());
            assertTrue(items.stream().anyMatch(item -> Long.valueOf(1).equals(item.getId()) && "PERFUME".equals(item.getTipoProduto())));
        }

        @Test
        @DisplayName("deve retornar lista vazia quando nenhum produto encontrado")
        void deveRetornarListaVazia() {
            when(produtoRepository.buscarAtivosParaVenda(null, "XYZ"))
                    .thenReturn(Collections.emptyList());

            List<ProdutoResponseDTO> resultado = vendaService.buscarItensParaVenda("XYZ");

            assertTrue(resultado.isEmpty());
        }
    }
}
