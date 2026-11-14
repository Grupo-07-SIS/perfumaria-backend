package com.perfumaria.repository;

import com.perfumaria.model.ItensVenda;
import com.perfumaria.model.Venda;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItensVendaRepository extends JpaRepository<ItensVenda, Long> {

    List<ItensVenda> findByVenda(Venda venda);

    @EntityGraph(attributePaths = "produto")
    List<ItensVenda> findByVendaIn(List<Venda> vendas);
}
