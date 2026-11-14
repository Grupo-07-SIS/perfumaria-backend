package com.perfumaria.repository;

import com.perfumaria.model.PerguntaSegurancaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PerguntaSegurancaRepository extends JpaRepository<PerguntaSegurancaUsuario, Long> {
    List<PerguntaSegurancaUsuario> findByUsuarioIdUsuarioOrderByOrdem(UUID id);
    void deleteByUsuarioIdUsuario(UUID id);
}