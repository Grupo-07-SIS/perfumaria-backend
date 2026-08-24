package com.perfumaria.repository;

import com.perfumaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FuncionarioRepository extends JpaRepository<Usuario, UUID> {
    boolean existsByEmail(String email);
    List<Usuario> findAllByTipoUsuarioIsNotNull();
    List<Usuario> findAllByTipoUsuarioIsNotNullAndNomeContainingIgnoreCase(String nome);
}
