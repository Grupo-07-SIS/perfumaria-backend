package com.perfumaria.repository;

import com.perfumaria.model.DecantsPreco;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecantsPrecoRepository extends JpaRepository<DecantsPreco, Long> {

    Page<DecantsPreco> findByPerfume_IdProduto(Long perfumeId, Pageable pageable);

    Page<DecantsPreco> findByPerfume_NomeContainingIgnoreCase(String busca, Pageable pageable);

    boolean existsByPerfume_IdProduto(Long perfumeId);

    boolean existsByPerfume_IdProdutoAndIdNot(Long perfumeId, Long id);
}