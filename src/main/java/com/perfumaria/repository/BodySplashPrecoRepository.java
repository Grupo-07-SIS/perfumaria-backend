package com.perfumaria.repository;

import com.perfumaria.model.BodySplashPreco;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BodySplashPrecoRepository extends JpaRepository<BodySplashPreco, Long> {

    Optional<BodySplashPreco> findByProduto_IdProduto(Long produtoId);

    boolean existsByProduto_IdProduto(Long produtoId);

    boolean existsByProduto_IdProdutoAndIdNot(Long produtoId, Long id);
}
