package com.perfumaria.repository;
import com.perfumaria.model.Cliente;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByTelefone(String telefone);

    boolean existsByTelefoneAndIdClienteNot(String telefone, Long idCliente);

    List<Cliente> findByNomeContainingIgnoreCase(String nome);
}
