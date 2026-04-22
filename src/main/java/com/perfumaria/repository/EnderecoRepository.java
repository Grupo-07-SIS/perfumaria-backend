package com.perfumaria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.perfumaria.model.Endereco;

public interface EnderecoRepository extends JpaRepository<Endereco, Long> {
}
