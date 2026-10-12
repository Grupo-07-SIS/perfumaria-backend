package com.perfumaria.service;

import com.perfumaria.dto.dashboard.DashboardKpisDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.model.Cliente;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.TipoDesconto;
import com.perfumaria.model.Usuario;
import com.perfumaria.model.Venda;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.UsuarioRepository;
import com.perfumaria.repository.VendaRepository;
import com.perfumaria.repository.VendaTotaisProjection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private OrganizacaoAutenticadaService organizacaoService;

    @InjectMocks
    private DashboardService dashboardService;

    @BeforeEach
    void autenticarUsuario() {
        Organizacao organizacao = new Organizacao();
        organizacao.setIdOrganizacao(7L);
        organizacao.setLimite(12);
        Usuario usuario = new Usuario();
        usuario.setOrganizacao(organizacao);
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("admin@perfumaria.com", null));
        lenient().when(organizacaoService.obter()).thenReturn(organizacao);
    }

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveConsolidarKpisComQueriesAgregadas() {
        LocalDate dataInicio = LocalDate.of(2026, 3, 1);
        LocalDate dataFim = LocalDate.of(2026, 3, 31);
        VendaTotaisProjection totais = mock(VendaTotaisProjection.class);
        VendaTotaisProjection totaisAnteriores = mock(VendaTotaisProjection.class);

        when(totais.getTotalVendas()).thenReturn(20L);
        when(totais.getTotalVendasFinalizadas()).thenReturn(8L);
        when(totais.getFaturamentoTotal()).thenReturn(200.0);
        when(totaisAnteriores.getTotalVendas()).thenReturn(10L);
        when(totaisAnteriores.getTotalVendasFinalizadas()).thenReturn(5L);
        when(totaisAnteriores.getFaturamentoTotal()).thenReturn(100.0);
        when(vendaRepository.buscarTotaisDashboard(7L, dataInicio.atStartOfDay(), dataFim.plusDays(1).atStartOfDay())).thenReturn(totais);
        when(vendaRepository.buscarCustoVendasFinalizadas(7L, dataInicio.atStartOfDay(), dataFim.plusDays(1).atStartOfDay())).thenReturn(100.0);
        when(vendaRepository.buscarTotaisDashboard(7L, LocalDate.of(2026, 1, 29).atStartOfDay(), dataInicio.atStartOfDay()))
            .thenReturn(totaisAnteriores);
        when(vendaRepository.buscarCustoVendasFinalizadas(
            7L, LocalDate.of(2026, 1, 29).atStartOfDay(), dataInicio.atStartOfDay())).thenReturn(75.0);
        when(clienteRepository.countByOrganizacao_IdOrganizacaoAndStatus(7L, 1)).thenReturn(8L);
        when(produtoRepository.countByOrganizacao_IdOrganizacaoAndStatusAndEstoqueAtualLessThanEqual(7L, 1, 12))
            .thenReturn(3L);

        DashboardKpisDTO resultado = dashboardService.buscarKpis(dataInicio, dataFim);

        assertAll(
            () -> assertEquals(20L, resultado.getVendasPeriodo().getVendas()),
            () -> assertEquals(100.0, resultado.getVendasPeriodo().getComparacaoPeriodoAnterior()),
            () -> assertEquals(200.0, resultado.getFaturamentoPeriodo().getValor()),
            () -> assertEquals(100.0, resultado.getFaturamentoPeriodo().getComparacaoAnterior()),
            () -> assertEquals(50.0, resultado.getMargemLucro().getValor()),
            () -> assertEquals(100.0, resultado.getMargemLucro().getComparacaoAnterior()),
            () -> assertEquals(25.0, resultado.getTicketMedio().getValor()),
            () -> assertEquals(25.0, resultado.getTicketMedio().getComparacaoAnterior()),
            () -> assertEquals(8L, resultado.getClientesCadastrados()),
            () -> assertEquals(3L, resultado.getProdutosCriticos())
        );
        verify(vendaRepository, never()).findAll();
        verify(produtoRepository, never()).findAll();
        verify(produtoRepository).countByOrganizacao_IdOrganizacaoAndStatusAndEstoqueAtualLessThanEqual(7L, 1, 12);
        verify(clienteRepository, never()).findAll();
    }

        @Test
        void deveUsarTodosOsDadosSemComparacaoQuandoPeriodoNaoInformado() {
        VendaTotaisProjection totais = mock(VendaTotaisProjection.class);
        when(totais.getTotalVendas()).thenReturn(4L);
        when(totais.getTotalVendasFinalizadas()).thenReturn(3L);
        when(totais.getFaturamentoTotal()).thenReturn(100.0);
        when(vendaRepository.buscarTotaisDashboard(7L, null, null)).thenReturn(totais);
        when(vendaRepository.buscarCustoVendasFinalizadas(7L, null, null)).thenReturn(60.0);
        when(clienteRepository.countByOrganizacao_IdOrganizacaoAndStatus(7L, 1)).thenReturn(5L);
        when(produtoRepository.countByOrganizacao_IdOrganizacaoAndStatusAndEstoqueAtualLessThanEqual(7L, 1, 12))
            .thenReturn(2L);

        DashboardKpisDTO resultado = dashboardService.buscarKpis(null, null);

        assertAll(
            () -> assertEquals(0.0, resultado.getVendasPeriodo().getComparacaoPeriodoAnterior()),
            () -> assertEquals(0.0, resultado.getFaturamentoPeriodo().getComparacaoAnterior()),
            () -> assertEquals(40.0, resultado.getMargemLucro().getValor()),
            () -> assertEquals(0.0, resultado.getMargemLucro().getComparacaoAnterior()),
            () -> assertEquals(33.33, resultado.getTicketMedio().getValor()),
            () -> assertEquals(0.0, resultado.getTicketMedio().getComparacaoAnterior()),
            () -> assertEquals(5L, resultado.getClientesCadastrados())
        );
        }

    @Test
    void deveRejeitarDataInicialPosteriorADataFinal() {
        LocalDate dataInicio = LocalDate.of(2026, 4, 1);
        LocalDate dataFim = LocalDate.of(2026, 3, 31);

        assertThrows(DadosInvalidosException.class,
                () -> dashboardService.buscarKpis(dataInicio, dataFim));

        verifyNoInteractions(vendaRepository, produtoRepository, clienteRepository, usuarioRepository);
    }

        @Test
        void deveLimitarEstoqueCriticoAQuatroProdutos() {
        when(produtoRepository.buscarMaisCriticos(eq(7L), eq(12), argThat(page -> page.getPageSize() == 4)))
            .thenReturn(List.of());

        dashboardService.buscarEstoqueCritico();

        verify(produtoRepository).buscarMaisCriticos(
            eq(7L), eq(12), argThat(page -> page.getPageNumber() == 0 && page.getPageSize() == 4));
        }

        @Test
        void deveLimitarVendasRecentesASeis() {
        when(vendaRepository.findAllByOrganizacao_IdOrganizacaoOrderByDataHoraVendaDescIdVendaDesc(
            eq(7L), argThat(page -> page.getPageSize() == 6))).thenReturn(List.of());

        dashboardService.buscarVendasRecentes();

        verify(vendaRepository).findAllByOrganizacao_IdOrganizacaoOrderByDataHoraVendaDescIdVendaDesc(
            eq(7L), argThat(page -> page.getPageNumber() == 0 && page.getPageSize() == 6));
        }

        @Test
        void deveRetornarValorFinalDaVendaRecenteComDescontoEFrete() {
        Cliente cliente = new Cliente();
        cliente.setNome("Maria");
        Venda venda = new Venda();
        venda.setCliente(cliente);
        venda.setDataHoraVenda(LocalDate.of(2026, 3, 1).atTime(14, 30));
        venda.setValorTotal(100.0);
        venda.setDesconto(10.0);
        venda.setTipoDesconto(TipoDesconto.VALOR);
        venda.setValorFrete(5.0);
        when(vendaRepository.findAllByOrganizacao_IdOrganizacaoOrderByDataHoraVendaDescIdVendaDesc(
            eq(7L), any())).thenReturn(List.of(venda));

        var resultado = dashboardService.buscarVendasRecentes();

        assertEquals(95.0, resultado.vendas().get(0).valor().doubleValue());
        }

        @Test
        void deveLimitarTopProdutosACinco() {
        LocalDate dataInicio = LocalDate.of(2026, 3, 1);
        LocalDate dataFim = LocalDate.of(2026, 3, 31);
        when(vendaRepository.buscarTopProdutos(
            eq(7L), eq(dataInicio.atStartOfDay()), eq(dataFim.plusDays(1).atStartOfDay()), argThat(page -> page.getPageSize() == 5)))
            .thenReturn(List.of());

        dashboardService.buscarTopProdutos(dataInicio, dataFim);

        verify(vendaRepository).buscarTopProdutos(
            eq(7L), eq(dataInicio.atStartOfDay()), eq(dataFim.plusDays(1).atStartOfDay()),
            argThat(page -> page.getPageNumber() == 0 && page.getPageSize() == 5));
        }
}