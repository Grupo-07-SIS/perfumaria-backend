package com.perfumaria.repository;

import com.perfumaria.model.DecantsPreco;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface DecantsPrecoRepository extends JpaRepository<DecantsPreco, Long> {

    @Query("""
            select d from DecantsPreco d
            where d.status = 1 and d.perfume.status = 1
              and (:perfumeId is null or d.perfume.idProduto = :perfumeId)
              and (:busca is null or lower(d.perfume.nome) like lower(concat('%', :busca, '%')))
            """)
    Page<DecantsPreco> buscarAtivos(@Param("perfumeId") Long perfumeId,
                                   @Param("busca") String busca, Pageable pageable);

    @Query("""
            select d from DecantsPreco d
            where d.status = 1 and d.perfume.status = 1
              and d.perfume.organizacao.idOrganizacao = :organizacaoId
              and (:perfumeId is null or d.perfume.idProduto = :perfumeId)
              and (:busca is null or lower(d.perfume.nome) like lower(concat('%', :busca, '%')))
            """)
    Page<DecantsPreco> buscarAtivosPorOrganizacao(@Param("organizacaoId") Long organizacaoId,
                                                 @Param("perfumeId") Long perfumeId,
                                                 @Param("busca") String busca,
                                                 Pageable pageable);

    Optional<DecantsPreco> findByPerfume_IdProduto(Long perfumeId);

    Page<DecantsPreco> findByPerfume_IdProduto(Long perfumeId, Pageable pageable);

    Page<DecantsPreco> findByPerfume_NomeContainingIgnoreCase(String busca, Pageable pageable);

    boolean existsByPerfume_IdProduto(Long perfumeId);

    boolean existsByPerfume_IdProdutoAndIdNot(Long perfumeId, Long id);
}