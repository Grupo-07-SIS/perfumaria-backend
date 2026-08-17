package com.perfumaria.repository;

import com.perfumaria.model.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdFornecedorNot(String email, Long idFornecedor);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdFornecedorNot(String cnpj, Long idFornecedor);
}
