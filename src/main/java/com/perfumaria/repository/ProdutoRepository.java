package com.perfumaria.repository;

import com.perfumaria.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {

    List<Produto> findByNomeContainingIgnoreCase(String nome);

    List<Produto> findByCategoria_IdCategoria(Long idCategoria);

    int countByCategoria_IdCategoria(Long idCategoria);

    long countByEstoqueAtualLessThanEqual(Integer limite);
}
