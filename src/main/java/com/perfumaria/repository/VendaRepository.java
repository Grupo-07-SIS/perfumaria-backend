package com.perfumaria.repository;

import com.perfumaria.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface VendaRepository extends JpaRepository<Venda, Long>, JpaSpecificationExecutor<Venda> {
    Integer countByClienteIdCliente(Long idCliente);

    List<Venda> findByClienteNomeContainingIgnoreCase(String nomeCliente);

        @Query("""
                        select count(v) as totalVendas,
                                     coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA
                                                                         then v.valorTotal else 0.0 end), 0.0) as faturamentoTotal
                        from Venda v
                        where (:dataInicio is null or v.dataVenda >= :dataInicio)
                            and (:dataFim is null or v.dataVenda <= :dataFim)
                        """)
        VendaTotaisProjection buscarTotaisDashboard(@Param("dataInicio") LocalDate dataInicio,
                                                                                                 @Param("dataFim") LocalDate dataFim);

        @Query("""
                        select v.status as status, count(v) as total
                        from Venda v
                        where (:dataInicio is null or v.dataVenda >= :dataInicio)
                            and (:dataFim is null or v.dataVenda <= :dataFim)
                        group by v.status
                        """)
        List<VendasPorStatusProjection> contarPorStatusDashboard(@Param("dataInicio") LocalDate dataInicio,
                                                                                                                            @Param("dataFim") LocalDate dataFim);
}