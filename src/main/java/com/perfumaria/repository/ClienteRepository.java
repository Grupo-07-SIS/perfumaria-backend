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

    @org.springframework.data.jpa.repository.Query("select count(c) > 0 from Cliente c where lower(trim(c.email)) = lower(trim(:email))")
    boolean existsByEmail(@org.springframework.data.repository.query.Param("email") String email);

        @org.springframework.data.jpa.repository.Query("select count(c) > 0 from Cliente c where lower(trim(c.email)) = lower(trim(:email)) and c.idCliente <> :id")
        boolean existsByEmailAndIdClienteNot(@org.springframework.data.repository.query.Param("email") String email,
            @org.springframework.data.repository.query.Param("id") Long idCliente);

    long countByDataCadastroLessThanEqual(LocalDate dataFim);
    long countByOrganizacao_IdOrganizacaoAndStatus(Long organizacaoId, Integer status);
}
