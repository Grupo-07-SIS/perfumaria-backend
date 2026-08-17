package com.perfumaria.service;

import com.perfumaria.dto.dashboard.DashboardKpisDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.model.StatusVenda;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.VendaRepository;
import com.perfumaria.repository.VendaTotaisProjection;
import com.perfumaria.repository.VendasPorStatusProjection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

@Service
public class DashboardService {

    //todo: colocar limite de estoque critico em uma tabela de configuracoes
    private static final int LIMITE_ESTOQUE_CRITICO = 5;

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;

    public DashboardService(VendaRepository vendaRepository, ProdutoRepository produtoRepository,
                            ClienteRepository clienteRepository) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public DashboardKpisDTO buscarKpis(LocalDate dataInicio, LocalDate dataFim) {
        validarPeriodo(dataInicio, dataFim);

        VendaTotaisProjection totais = vendaRepository.buscarTotaisDashboard(dataInicio, dataFim);
        long totalVendas = totais.getTotalVendas();
        double faturamentoTotal = totais.getFaturamentoTotal();

        Map<StatusVenda, Long> vendasPorStatus = new EnumMap<>(StatusVenda.class);
        for (StatusVenda status : StatusVenda.values()) {
            vendasPorStatus.put(status, 0L);
        }
        for (VendasPorStatusProjection agrupamento : vendaRepository.contarPorStatusDashboard(dataInicio, dataFim)) {
            vendasPorStatus.put(agrupamento.getStatus(), agrupamento.getTotal());
        }
        long totalVendasFinalizadas = vendasPorStatus.get(StatusVenda.FINALIZADA);
        double ticketMedio = totalVendasFinalizadas == 0 ? 0.0 : faturamentoTotal / totalVendasFinalizadas;

        return new DashboardKpisDTO(
                faturamentoTotal,
                totalVendas,
                ticketMedio,
                produtoRepository.count(),
                clienteRepository.count(),
                produtoRepository.countByEstoqueAtualLessThanEqual(LIMITE_ESTOQUE_CRITICO),
                vendasPorStatus
        );
    }

    private void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new DadosInvalidosException("dataInicio deve ser anterior ou igual a dataFim");
        }
    }
}