package com.perfumaria.repository;

import com.perfumaria.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VendaRepository extends JpaRepository<Venda, Long>, JpaSpecificationExecutor<Venda> {
    Integer countByClienteIdCliente(Long idCliente);
    Integer countByClienteIdClienteAndOrganizacao_IdOrganizacao(Long idCliente, Long organizacaoId);
    List<Venda> findByClienteNomeContainingIgnoreCase(String nomeCliente);
    List<Venda> findAllByOrderByDataVendaDescIdVendaDesc(Pageable pageable);
    List<Venda> findAllByOrganizacao_IdOrganizacaoOrderByDataVendaDescIdVendaDesc(Long organizacaoId, Pageable pageable);
    Optional<Venda> findByIdVendaAndOrganizacao_IdOrganizacao(Long idVenda, Long organizacaoId);
    List<Venda> findByClienteNomeContainingIgnoreCaseAndOrganizacao_IdOrganizacao(String nomeCliente, Long organizacaoId);

    @Query("""
        select count(distinct case when v.status <> com.perfumaria.model.StatusVenda.CANCELADA then v.idVenda end) as totalVendas,
               count(distinct case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA then v.idVenda end) as totalVendasFinalizadas,
               coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA
                   then case when v.subtotal > 0
                       then i.precoTotal * greatest(0.0, (v.subtotal - least(v.subtotal,
                           case when v.tipoDesconto = com.perfumaria.model.TipoDesconto.PERCENTUAL
                               then v.subtotal * coalesce(v.desconto, 0.0) / 100.0
                               else coalesce(v.desconto, 0.0) end))) / v.subtotal
                       else i.precoTotal end
                   else 0.0 end), 0.0) as faturamentoTotal
        from Venda v left join ItensVenda i on i.venda = v
        where v.organizacao.idOrganizacao = :organizacaoId
          and (:dataInicio is null or v.dataVenda >= :dataInicio)
          and (:dataFim is null or v.dataVenda <= :dataFim)
        """)
    VendaTotaisProjection buscarTotaisDashboard(@Param("organizacaoId") Long organizacaoId,
                                                @Param("dataInicio") LocalDate dataInicio,
                                                @Param("dataFim") LocalDate dataFim);

    @Query("""
        select coalesce(sum(i.custoTotalSnapshot), 0.0)
        from ItensVenda i
        where i.venda.organizacao.idOrganizacao = :organizacaoId
          and i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and (:dataInicio is null or i.venda.dataVenda >= :dataInicio)
          and (:dataFim is null or i.venda.dataVenda <= :dataFim)
        """)
    Double buscarCustoVendasFinalizadas(@Param("organizacaoId") Long organizacaoId,
                                        @Param("dataInicio") LocalDate dataInicio,
                                        @Param("dataFim") LocalDate dataFim);

    @Query("""
        select count(i)
        from ItensVenda i
        where i.venda.organizacao.idOrganizacao = :organizacaoId
          and i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and i.custoTotalSnapshot is null
          and (:dataInicio is null or i.venda.dataVenda >= :dataInicio)
          and (:dataFim is null or i.venda.dataVenda <= :dataFim)
        """)
    long contarItensSemCustoSnapshot(@Param("organizacaoId") Long organizacaoId,
                                     @Param("dataInicio") LocalDate dataInicio,
                                     @Param("dataFim") LocalDate dataFim);

    @Query("""
        select i.produto.categoria.idCategoria as categoriaId,
               i.produto.categoria.nome as categoria,
               sum(case when i.venda.subtotal > 0
                   then i.precoTotal * greatest(0.0, (i.venda.subtotal - least(i.venda.subtotal,
                       case when i.venda.tipoDesconto = com.perfumaria.model.TipoDesconto.PERCENTUAL
                           then i.venda.subtotal * coalesce(i.venda.desconto, 0.0) / 100.0
                           else coalesce(i.venda.desconto, 0.0) end))) / i.venda.subtotal
                   else i.precoTotal end) as valor
        from ItensVenda i
        where i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and i.venda.organizacao.idOrganizacao = :organizacaoId
          and (:dataInicio is null or i.venda.dataVenda >= :dataInicio)
          and (:dataFim is null or i.venda.dataVenda <= :dataFim)
        group by i.produto.categoria.idCategoria, i.produto.categoria.nome
        order by valor desc
        """)
    List<CategoriaDistribuicaoProjection> buscarDistribuicaoCategorias(@Param("organizacaoId") Long organizacaoId,
                                                                        @Param("dataInicio") LocalDate dataInicio,
                                                                        @Param("dataFim") LocalDate dataFim);

    @Query("""
        select i.produto.idProduto as produtoId, i.produto.nome as nomeProduto,
               i.produto.categoria.nome as categoria, sum(i.quantidade) as quantidadeVendas
        from ItensVenda i
        where i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and i.venda.organizacao.idOrganizacao = :organizacaoId
          and (:dataInicio is null or i.venda.dataVenda >= :dataInicio)
          and (:dataFim is null or i.venda.dataVenda <= :dataFim)
        group by i.produto.idProduto, i.produto.nome, i.produto.categoria.nome
        order by sum(i.quantidade) desc, i.produto.idProduto asc
        """)
    List<TopProdutoProjection> buscarTopProdutos(@Param("organizacaoId") Long organizacaoId,
                                                  @Param("dataInicio") LocalDate dataInicio,
                                                  @Param("dataFim") LocalDate dataFim, Pageable pageable);

    @Query("""
        select function('year', v.dataHoraVenda) as ano, function('month', v.dataHoraVenda) as mes,
               function('day', v.dataHoraVenda) as dia, function('hour', v.dataHoraVenda) as hora,
               count(distinct v.idVenda) as vendas,
               coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA
                   then case when v.subtotal > 0
                       then i.precoTotal * greatest(0.0, (v.subtotal - least(v.subtotal,
                           case when v.tipoDesconto = com.perfumaria.model.TipoDesconto.PERCENTUAL
                               then v.subtotal * coalesce(v.desconto, 0.0) / 100.0 else coalesce(v.desconto, 0.0) end))) / v.subtotal
                       else i.precoTotal end else 0.0 end), 0.0) as faturamento
        from Venda v
        left join ItensVenda i on i.venda = v
        where v.organizacao.idOrganizacao = :organizacaoId and v.dataHoraVenda is not null
          and v.dataHoraVenda >= :inicio and v.dataHoraVenda < :fimExclusivo
          and v.status <> com.perfumaria.model.StatusVenda.CANCELADA
        group by function('year', v.dataHoraVenda), function('month', v.dataHoraVenda),
                 function('day', v.dataHoraVenda), function('hour', v.dataHoraVenda)
        """)
    List<SerieTemporalProjection> buscarSeriePorHora(@Param("organizacaoId") Long organizacaoId,
                                                      @Param("inicio") java.time.LocalDateTime inicio,
                                                      @Param("fimExclusivo") java.time.LocalDateTime fimExclusivo);

    @Query("""
        select function('year', v.dataVenda) as ano, function('month', v.dataVenda) as mes,
               function('day', v.dataVenda) as dia, count(distinct v.idVenda) as vendas,
               coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA
                   then case when v.subtotal > 0
                       then i.precoTotal * greatest(0.0, (v.subtotal - least(v.subtotal,
                           case when v.tipoDesconto = com.perfumaria.model.TipoDesconto.PERCENTUAL
                               then v.subtotal * coalesce(v.desconto, 0.0) / 100.0 else coalesce(v.desconto, 0.0) end))) / v.subtotal
                       else i.precoTotal end else 0.0 end), 0.0) as faturamento
        from Venda v
        left join ItensVenda i on i.venda = v
        where v.organizacao.idOrganizacao = :organizacaoId
          and v.dataVenda >= :inicio and v.dataVenda <= :fim
          and v.status <> com.perfumaria.model.StatusVenda.CANCELADA
        group by function('year', v.dataVenda), function('month', v.dataVenda), function('day', v.dataVenda)
        """)
    List<SerieTemporalProjection> buscarSeriePorDia(@Param("organizacaoId") Long organizacaoId,
                                                     @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("""
        select function('year', v.dataVenda) as ano, function('month', v.dataVenda) as mes,
               count(distinct v.idVenda) as vendas,
               coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA
                   then case when v.subtotal > 0
                       then i.precoTotal * greatest(0.0, (v.subtotal - least(v.subtotal,
                           case when v.tipoDesconto = com.perfumaria.model.TipoDesconto.PERCENTUAL
                               then v.subtotal * coalesce(v.desconto, 0.0) / 100.0 else coalesce(v.desconto, 0.0) end))) / v.subtotal
                       else i.precoTotal end else 0.0 end), 0.0) as faturamento
        from Venda v
        left join ItensVenda i on i.venda = v
        where v.organizacao.idOrganizacao = :organizacaoId
          and v.dataVenda >= :inicio and v.dataVenda <= :fim
          and v.status <> com.perfumaria.model.StatusVenda.CANCELADA
        group by function('year', v.dataVenda), function('month', v.dataVenda)
        """)
    List<SerieTemporalProjection> buscarSeriePorMes(@Param("organizacaoId") Long organizacaoId,
                                                     @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
