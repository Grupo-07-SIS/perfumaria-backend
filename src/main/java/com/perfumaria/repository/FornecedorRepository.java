package com.perfumaria.repository;

import com.perfumaria.model.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    List<Fornecedor> findAllByNomeContainingIgnoreCase(String nome);

        @Query("""
            select fornecedor from Fornecedor fornecedor
            where lower(fornecedor.nome) like lower(concat('%', :busca, '%'))
               or lower(fornecedor.email) like lower(concat('%', :busca, '%'))
               or fornecedor.cnpj like concat('%', :busca, '%')
            """)
        List<Fornecedor> buscar(@Param("busca") String busca);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdFornecedorNot(String email, Long idFornecedor);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdFornecedorNot(String cnpj, Long idFornecedor);
}
