package com.perfumaria.repository;

import com.perfumaria.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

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
                        select coalesce(sum(i.quantidade * coalesce(i.produto.precoPago, 0.0)), 0.0)
                        from ItensVenda i
                        where i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
                            and (:dataInicio is null or i.venda.dataVenda >= :dataInicio)
                            and (:dataFim is null or i.venda.dataVenda <= :dataFim)
                        """)
        Double buscarCustoVendasFinalizadas(@Param("dataInicio") LocalDate dataInicio,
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

                List<Venda> findAllByOrderByDataVendaDescIdVendaDesc(Pageable pageable);

                @Query("""
                                                select i.produto.categoria.idCategoria as categoriaId,
                                                             i.produto.categoria.nome as categoria,
                                                             sum(i.precoTotal) as valor
                                                from ItensVenda i
                                                where i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
                                                    and (:dataInicio is null or i.venda.dataVenda >= :dataInicio)
                                                    and (:dataFim is null or i.venda.dataVenda <= :dataFim)
                                                group by i.produto.categoria.idCategoria, i.produto.categoria.nome
                                                order by sum(i.precoTotal) desc
                                                """)
                List<CategoriaDistribuicaoProjection> buscarDistribuicaoCategorias(
                                                @Param("dataInicio") LocalDate dataInicio,
                                                @Param("dataFim") LocalDate dataFim);

                @Query("""
                                                select i.produto.idProduto as produtoId,
                                                             i.produto.nome as nomeProduto,
                                                             i.produto.categoria.nome as categoria,
                                                             sum(i.quantidade) as quantidadeVendas
                                                from ItensVenda i
                                                where i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
                                                    and (:dataInicio is null or i.venda.dataVenda >= :dataInicio)
                                                    and (:dataFim is null or i.venda.dataVenda <= :dataFim)
                                                group by i.produto.idProduto, i.produto.nome, i.produto.categoria.nome
                                                order by sum(i.quantidade) desc, i.produto.idProduto asc
                                                """)
                List<TopProdutoProjection> buscarTopProdutos(
                                                @Param("dataInicio") LocalDate dataInicio,
                                                @Param("dataFim") LocalDate dataFim,
                                                Pageable pageable);
}