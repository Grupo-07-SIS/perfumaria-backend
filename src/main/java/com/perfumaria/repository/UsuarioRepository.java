package com.perfumaria.repository;

import com.perfumaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByEmail(String email);

    @org.springframework.data.jpa.repository.Query("select u.idUsuario from Usuario u where u.email = :email")
    Optional<UUID> idByEmail(@org.springframework.data.repository.query.Param("email") String email);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u where u.idUsuario = :id")
    Optional<Usuario> lockById(@org.springframework.data.repository.query.Param("id") UUID id);
    boolean existsByEmailIgnoreCase(String email);
}
