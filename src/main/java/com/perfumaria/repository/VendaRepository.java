package com.perfumaria.repository;

import com.perfumaria.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VendaRepository extends JpaRepository<Venda, Long> {
    Integer countByClienteIdCliente(Long idCliente);

    List<Venda> findByClienteNomeContainingIgnoreCase(String nomeCliente);
}