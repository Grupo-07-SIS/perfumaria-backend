package com.perfumaria.repository;

import com.perfumaria.model.Categoria;
import com.perfumaria.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {

    List<Produto> findByNomeContainingIgnoreCase(String nome);

    @Query("""
            select p from Produto p
            where p.status = 1
              and (:organizacaoId is null or p.organizacao.idOrganizacao = :organizacaoId)
              and lower(p.nome) like lower(concat('%', :nome, '%'))
            """)
    List<Produto> buscarAtivosParaVenda(@Param("organizacaoId") Long organizacaoId, @Param("nome") String nome);

    List<Produto> findByCategoria_NomeIgnoreCaseOrderByNomeAsc(String nomeCategoria);

    int countByCategoria_IdCategoria(Long idCategoria);

    @Query("""
            select distinct p.categoria.idCategoria from Produto p
            where p.status = 1
              and p.organizacao.idOrganizacao = :organizacaoId
              and lower(p.tipoProduto.codigo) = lower(:tipoProduto)
            """)
    List<Long> buscarCategoriasAtivasPorTipo(@Param("organizacaoId") Long organizacaoId,
                                             @Param("tipoProduto") String tipoProduto);

    @Modifying(flushAutomatically = true)
    @Query("update Produto p set p.estoqueAtual = p.estoqueAtual - :quantidade where p.idProduto = :id and p.status = 1 and p.estoqueAtual >= :quantidade")
    int reservarEstoque(@Param("id") Long id, @Param("quantidade") Integer quantidade);

    @Modifying(flushAutomatically = true)
    @Query("update Produto p set p.estoqueAtual = p.estoqueAtual + :quantidade where p.idProduto = :id")
    int devolverEstoque(@Param("id") Long id, @Param("quantidade") Integer quantidade);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Produto p set p.categoria = :destino where p.categoria.idCategoria = :origemId")
    int reassociarCategoria(@Param("origemId") Long origemId, @Param("destino") Categoria destino);

        long countByOrganizacao_IdOrganizacaoAndStatusAndEstoqueAtualLessThanEqual(
            Long idOrganizacao, Integer status, Integer limite);

        @Query("""
                        select p
                        from Produto p
                        where p.organizacao.idOrganizacao = :organizacaoId
                            and p.status = 1
                            and p.estoqueAtual >= 0
                            and p.estoqueAtual <= :limite
                        order by case when p.estoqueAtual = 0 then 0 else 1 end,
                                         p.estoqueAtual asc,
                                         p.idProduto asc
                        """)
        List<Produto> buscarMaisCriticos(@Param("organizacaoId") Long organizacaoId,
                                                                         @Param("limite") Integer limite,
                                                                         Pageable pageable);
}
