package com.perfumaria.repository;
import com.perfumaria.model.Cliente;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long>, JpaSpecificationExecutor<Cliente> {

    boolean existsByTelefone(String telefone);

    boolean existsByTelefoneAndIdClienteNot(String telefone, Long idCliente);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdClienteNot(String email, Long idCliente);

    long countByDataCadastroLessThanEqual(LocalDate dataFim);
    long countByOrganizacao_IdOrganizacaoAndStatus(Long organizacaoId, Integer status);
}
