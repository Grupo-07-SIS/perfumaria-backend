package com.perfumaria.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.perfumaria.model.Endereco;

public interface EnderecoRepository extends JpaRepository<Endereco, Long> {
    List<Endereco> findByClienteIdCliente(Long idCliente);
}
