package com.perfumaria.service;

import com.perfumaria.dto.dashboard.DashboardKpisDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.model.StatusVenda;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.VendaRepository;
import com.perfumaria.repository.VendaTotaisProjection;
import com.perfumaria.repository.VendasPorStatusProjection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void deveConsolidarKpisComQueriesAgregadas() {
        LocalDate dataInicio = LocalDate.of(2026, 3, 1);
        LocalDate dataFim = LocalDate.of(2026, 3, 31);
        VendaTotaisProjection totais = mock(VendaTotaisProjection.class);
        VendasPorStatusProjection finalizadas = mock(VendasPorStatusProjection.class);

        when(totais.getTotalVendas()).thenReturn(2L);
        when(totais.getFaturamentoTotal()).thenReturn(599.90);
        when(finalizadas.getStatus()).thenReturn(StatusVenda.FINALIZADA);
        when(finalizadas.getTotal()).thenReturn(1L);
        when(vendaRepository.buscarTotaisDashboard(dataInicio, dataFim)).thenReturn(totais);
        when(vendaRepository.contarPorStatusDashboard(dataInicio, dataFim)).thenReturn(List.of(finalizadas));
        when(produtoRepository.count()).thenReturn(12L);
        when(clienteRepository.count()).thenReturn(8L);
        when(produtoRepository.countByEstoqueAtualLessThanEqual(5)).thenReturn(3L);

        DashboardKpisDTO resultado = dashboardService.buscarKpis(dataInicio, dataFim);

        assertAll(
                () -> assertEquals(599.90, resultado.getFaturamentoTotal()),
                () -> assertEquals(2L, resultado.getTotalVendas()),
                () -> assertEquals(599.90, resultado.getTicketMedio()),
                () -> assertEquals(12L, resultado.getTotalProdutos()),
                () -> assertEquals(8L, resultado.getTotalClientes()),
                () -> assertEquals(3L, resultado.getEstoqueCritico()),
                () -> assertEquals(1L, resultado.getVendasPorStatus().get(StatusVenda.FINALIZADA)),
                () -> assertEquals(0L, resultado.getVendasPorStatus().get(StatusVenda.PENDENTE)),
                () -> assertEquals(0L, resultado.getVendasPorStatus().get(StatusVenda.CANCELADA))
        );
        verify(vendaRepository, never()).findAll();
        verify(produtoRepository, never()).findAll();
        verify(clienteRepository, never()).findAll();
    }

    @Test
    void deveRejeitarDataInicialPosteriorADataFinal() {
        LocalDate dataInicio = LocalDate.of(2026, 4, 1);
        LocalDate dataFim = LocalDate.of(2026, 3, 31);

        assertThrows(DadosInvalidosException.class,
                () -> dashboardService.buscarKpis(dataInicio, dataFim));

        verifyNoInteractions(vendaRepository, produtoRepository, clienteRepository);
    }
}