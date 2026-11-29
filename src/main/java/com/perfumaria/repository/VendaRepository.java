package com.perfumaria.repository;

import com.perfumaria.model.Venda;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VendaRepository extends JpaRepository<Venda, Long>, JpaSpecificationExecutor<Venda> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venda v where v.idVenda = :id")
    Optional<Venda> findByIdForUpdate(@Param("id") Long id);

    Integer countByClienteIdCliente(Long idCliente);
    Integer countByClienteIdClienteAndOrganizacao_IdOrganizacao(Long idCliente, Long organizacaoId);
    List<Venda> findByClienteNomeContainingIgnoreCase(String nomeCliente);
    List<Venda> findAllByOrderByDataHoraVendaDescIdVendaDesc(Pageable pageable);
    List<Venda> findAllByOrganizacao_IdOrganizacaoOrderByDataHoraVendaDescIdVendaDesc(Long organizacaoId, Pageable pageable);
    Optional<Venda> findByIdVendaAndOrganizacao_IdOrganizacao(Long idVenda, Long organizacaoId);
    List<Venda> findByClienteNomeContainingIgnoreCaseAndOrganizacao_IdOrganizacao(String nomeCliente, Long organizacaoId);

    @Query("""
        select distinct v.formaPagamento
        from Venda v
        where v.formaPagamento is not null
          and (:organizacaoId is null or v.organizacao.idOrganizacao = :organizacaoId)
        """)
    List<String> buscarFormasPagamentoDistintas(@Param("organizacaoId") Long organizacaoId);

    @Query("""
        select coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA then 1L else 0L end), 0L) as finalizadas,
               coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.CANCELADA then 1L else 0L end), 0L) as canceladas,
               coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.PENDENTE then 1L else 0L end), 0L) as pendentes,
               coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA
                   then coalesce(v.valorTotal, 0.0)
                       - case when v.tipoDesconto = com.perfumaria.model.TipoDesconto.PERCENTUAL
                           then coalesce(v.valorTotal, 0.0) * coalesce(v.desconto, 0.0) / 100.0
                           else coalesce(v.desconto, 0.0) end
                       + coalesce(v.valorFrete, 0.0)
                   else 0.0 end), 0.0) as faturamento
        from Venda v
        where (:organizacaoId is null or v.organizacao.idOrganizacao = :organizacaoId)
        """)
    VendaResumoProjection buscarResumo(@Param("organizacaoId") Long organizacaoId);

    @Query("""
        select new com.perfumaria.dto.dashboard.VendasPorCanalResponse(
            coalesce(sum(case when v.tipoVenda = com.perfumaria.model.TipoVenda.PRESENCIAL then 1L else 0L end), 0L),
            coalesce(sum(case when v.tipoVenda = com.perfumaria.model.TipoVenda.ONLINE
                and v.canalVendaOnline = com.perfumaria.model.CanalVendaOnline.WHATSAPP then 1L else 0L end), 0L),
            coalesce(sum(case when v.tipoVenda = com.perfumaria.model.TipoVenda.ONLINE
                and v.canalVendaOnline = com.perfumaria.model.CanalVendaOnline.SITE then 1L else 0L end), 0L))
        from Venda v
        where v.organizacao.idOrganizacao = :organizacaoId
          and v.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and (:dataInicio is null or v.dataHoraVenda >= :dataInicio)
          and (:fimExclusivo is null or v.dataHoraVenda < :fimExclusivo)
        """)
    com.perfumaria.dto.dashboard.VendasPorCanalResponse buscarVendasPorCanal(
            @Param("organizacaoId") Long organizacaoId,
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("fimExclusivo") LocalDateTime fimExclusivo);

    @Query("""
        select count(distinct case when v.status <> com.perfumaria.model.StatusVenda.CANCELADA then v.idVenda end) as totalVendas,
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
          and (:dataInicio is null or v.dataHoraVenda >= :dataInicio)
          and (:fimExclusivo is null or v.dataHoraVenda < :fimExclusivo)
        """)
    VendaTotaisProjection buscarTotaisDashboard(@Param("organizacaoId") Long organizacaoId,
                                                @Param("dataInicio") LocalDateTime dataInicio,
                                                @Param("fimExclusivo") LocalDateTime fimExclusivo);

    @Query("""
        select coalesce(sum(i.custoTotalSnapshot), 0.0)
        from ItensVenda i
        where i.venda.organizacao.idOrganizacao = :organizacaoId
          and i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and (:dataInicio is null or i.venda.dataHoraVenda >= :dataInicio)
          and (:fimExclusivo is null or i.venda.dataHoraVenda < :fimExclusivo)
        """)
    Double buscarCustoVendasFinalizadas(@Param("organizacaoId") Long organizacaoId,
                                        @Param("dataInicio") LocalDateTime dataInicio,
                                        @Param("fimExclusivo") LocalDateTime fimExclusivo);

    @Query("""
        select count(i)
        from ItensVenda i
        where i.venda.organizacao.idOrganizacao = :organizacaoId
          and i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and i.custoTotalSnapshot is null
          and (:dataInicio is null or i.venda.dataHoraVenda >= :dataInicio)
          and (:fimExclusivo is null or i.venda.dataHoraVenda < :fimExclusivo)
        """)
    long contarItensSemCustoSnapshot(@Param("organizacaoId") Long organizacaoId,
                                     @Param("dataInicio") LocalDateTime dataInicio,
                                     @Param("fimExclusivo") LocalDateTime fimExclusivo);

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
          and (:dataInicio is null or i.venda.dataHoraVenda >= :dataInicio)
          and (:fimExclusivo is null or i.venda.dataHoraVenda < :fimExclusivo)
        group by i.produto.categoria.idCategoria, i.produto.categoria.nome
        order by valor desc
        """)
    List<CategoriaDistribuicaoProjection> buscarDistribuicaoCategorias(@Param("organizacaoId") Long organizacaoId,
                                                                        @Param("dataInicio") LocalDateTime dataInicio,
                                                                        @Param("fimExclusivo") LocalDateTime fimExclusivo);

    @Query("""
        select i.tipoItem as tipoItem,
               t.codigo as tipoProduto,
               sum(case when i.venda.subtotal > 0
                   then i.precoTotal * greatest(0.0, (i.venda.subtotal - least(i.venda.subtotal,
                       case when i.venda.tipoDesconto = com.perfumaria.model.TipoDesconto.PERCENTUAL
                           then i.venda.subtotal * coalesce(i.venda.desconto, 0.0) / 100.0
                           else coalesce(i.venda.desconto, 0.0) end))) / i.venda.subtotal
                   else i.precoTotal end) as valor
        from ItensVenda i
        left join i.produto p
        left join p.tipoProduto t
        where i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and i.venda.organizacao.idOrganizacao = :organizacaoId
          and (:dataInicio is null or i.venda.dataHoraVenda >= :dataInicio)
          and (:fimExclusivo is null or i.venda.dataHoraVenda < :fimExclusivo)
        group by i.tipoItem, t.codigo
        """)
    List<TipoProdutoDistribuicaoProjection> buscarDistribuicaoTiposProduto(@Param("organizacaoId") Long organizacaoId,
                                                                            @Param("dataInicio") LocalDateTime dataInicio,
                                                                            @Param("fimExclusivo") LocalDateTime fimExclusivo);

    @Query("""
        select i.produto.idProduto as produtoId, i.produto.nome as nomeProduto,
               i.produto.categoria.nome as categoria, sum(i.quantidade) as quantidadeVendas
        from ItensVenda i
        where i.venda.status = com.perfumaria.model.StatusVenda.FINALIZADA
          and i.venda.organizacao.idOrganizacao = :organizacaoId
          and (:dataInicio is null or i.venda.dataHoraVenda >= :dataInicio)
          and (:fimExclusivo is null or i.venda.dataHoraVenda < :fimExclusivo)
        group by i.produto.idProduto, i.produto.nome, i.produto.categoria.nome
        order by sum(i.quantidade) desc, i.produto.idProduto asc
        """)
    List<TopProdutoProjection> buscarTopProdutos(@Param("organizacaoId") Long organizacaoId,
                                                  @Param("dataInicio") LocalDateTime dataInicio,
                                                  @Param("fimExclusivo") LocalDateTime fimExclusivo, Pageable pageable);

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
                                                      @Param("inicio") LocalDateTime inicio,
                                                      @Param("fimExclusivo") LocalDateTime fimExclusivo);

    @Query("""
        select function('year', v.dataHoraVenda) as ano, function('month', v.dataHoraVenda) as mes,
               function('day', v.dataHoraVenda) as dia, count(distinct v.idVenda) as vendas,
               coalesce(sum(case when v.status = com.perfumaria.model.StatusVenda.FINALIZADA
                   then case when v.subtotal > 0
                       then i.precoTotal * greatest(0.0, (v.subtotal - least(v.subtotal,
                           case when v.tipoDesconto = com.perfumaria.model.TipoDesconto.PERCENTUAL
                               then v.subtotal * coalesce(v.desconto, 0.0) / 100.0 else coalesce(v.desconto, 0.0) end))) / v.subtotal
                       else i.precoTotal end else 0.0 end), 0.0) as faturamento
        from Venda v
        left join ItensVenda i on i.venda = v
        where v.organizacao.idOrganizacao = :organizacaoId
          and v.dataHoraVenda >= :inicio and v.dataHoraVenda < :fimExclusivo
          and v.status <> com.perfumaria.model.StatusVenda.CANCELADA
        group by function('year', v.dataHoraVenda), function('month', v.dataHoraVenda), function('day', v.dataHoraVenda)
        """)
    List<SerieTemporalProjection> buscarSeriePorDia(@Param("organizacaoId") Long organizacaoId,
                                                     @Param("inicio") LocalDateTime inicio,
                                                     @Param("fimExclusivo") LocalDateTime fimExclusivo);

    @Query("""
        select function('year', v.dataHoraVenda) as ano, function('month', v.dataHoraVenda) as mes,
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
          and v.dataHoraVenda >= :inicio and v.dataHoraVenda < :fimExclusivo
          and v.status <> com.perfumaria.model.StatusVenda.CANCELADA
        group by function('year', v.dataHoraVenda), function('month', v.dataHoraVenda)
        """)
    List<SerieTemporalProjection> buscarSeriePorMes(@Param("organizacaoId") Long organizacaoId,
                                                     @Param("inicio") LocalDateTime inicio,
                                                     @Param("fimExclusivo") LocalDateTime fimExclusivo);
}
