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

    @Query("select count(f) > 0 from Fornecedor f where lower(trim(f.email)) = lower(trim(:email))")
    boolean existsByEmail(@Param("email") String email);

    @Query("select count(f) > 0 from Fornecedor f where lower(trim(f.email)) = lower(trim(:email)) and f.idFornecedor <> :id")
    boolean existsByEmailAndIdFornecedorNot(@Param("email") String email, @Param("id") Long idFornecedor);

    boolean existsByTelefone(String telefone);

    boolean existsByTelefoneAndIdFornecedorNot(String telefone, Long idFornecedor);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdFornecedorNot(String cnpj, Long idFornecedor);
}
