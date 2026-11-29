package com.perfumaria.repository;

import com.perfumaria.model.BodySplashPreco;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BodySplashPrecoRepository extends JpaRepository<BodySplashPreco, Long> {

    @Query("""
            select b from BodySplashPreco b
            where b.status = 1 and b.produto.status = 1
              and (:produtoId is null or b.produto.idProduto = :produtoId)
              and (:busca is null or lower(b.produto.nome) like lower(concat('%', :busca, '%')))
            order by b.id
            """)
    Page<BodySplashPreco> buscarAtivos(@Param("produtoId") Long produtoId,
                                      @Param("busca") String busca, Pageable pageable);

    @Query("""
            select b from BodySplashPreco b
            where b.status = 1 and b.produto.status = 1
              and b.produto.organizacao.idOrganizacao = :organizacaoId
              and (:produtoId is null or b.produto.idProduto = :produtoId)
              and (:busca is null or lower(b.produto.nome) like lower(concat('%', :busca, '%')))
            order by b.id
            """)
    Page<BodySplashPreco> buscarAtivosPorOrganizacao(@Param("organizacaoId") Long organizacaoId,
                                                    @Param("produtoId") Long produtoId,
                                                    @Param("busca") String busca,
                                                    Pageable pageable);

    Optional<BodySplashPreco> findByProduto_IdProduto(Long produtoId);

    @Query("""
            select b from BodySplashPreco b join fetch b.produto p
            where b.status = 1 and p.status = 1
              and (:organizacaoId is null or p.organizacao.idOrganizacao = :organizacaoId)
              and lower(p.nome) like lower(concat('%', :nome, '%'))
            """)
    List<BodySplashPreco> buscarAtivosParaVenda(@Param("organizacaoId") Long organizacaoId, @Param("nome") String nome);

    Page<BodySplashPreco> findByProduto_IdProduto(Long produtoId, Pageable pageable);

    Page<BodySplashPreco> findByProduto_NomeContainingIgnoreCase(String busca, Pageable pageable);

    boolean existsByProduto_IdProduto(Long produtoId);

    boolean existsByProduto_IdProdutoAndIdNot(Long produtoId, Long id);
}
