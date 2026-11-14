package com.perfumaria.repository;

import com.perfumaria.model.RecuperacaoSenha;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface RecuperacaoSenhaRepository extends JpaRepository<RecuperacaoSenha, Long> {
    // Projeções evitam carregar entidade antes do lock do usuário (ordem global de locks).
    @Query("select r.usuario.idUsuario from RecuperacaoSenha r where r.tokenDesafioHash = :hash")
    Optional<UUID> usuarioDesafio(@Param("hash") String hash);
    @Query("select r.usuario.idUsuario from RecuperacaoSenha r where r.tokenRedefinicaoHash = :hash")
    Optional<UUID> usuarioRedefinicao(@Param("hash") String hash);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RecuperacaoSenha> findByTokenDesafioHash(String hash);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RecuperacaoSenha> findByTokenRedefinicaoHash(String hash);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<RecuperacaoSenha> findByUsuarioIdUsuario(UUID id);
}