package com.perfumaria.repository;

import com.perfumaria.model.BodySplashPreco;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BodySplashPrecoRepository extends JpaRepository<BodySplashPreco, Long> {

    Page<BodySplashPreco> findByProduto_IdProduto(Long produtoId, Pageable pageable);

    Page<BodySplashPreco> findByProduto_NomeContainingIgnoreCase(String busca, Pageable pageable);

    boolean existsByProduto_IdProduto(Long produtoId);

    boolean existsByProduto_IdProdutoAndIdNot(Long produtoId, Long id);
}
