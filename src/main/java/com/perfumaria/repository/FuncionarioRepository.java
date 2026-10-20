package com.perfumaria.repository;

import com.perfumaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FuncionarioRepository extends JpaRepository<Usuario, UUID> {
    @Query("select count(u) > 0 from Usuario u where lower(trim(u.email)) = lower(trim(:email))")
    boolean existsByEmail(@Param("email") String email);
    List<Usuario> findAllByTipoUsuarioIsNotNull();
    List<Usuario> findAllByTipoUsuarioIsNotNullAndNomeContainingIgnoreCase(String nome);

        @Query("""
                        select usuario from Usuario usuario
                        where usuario.tipoUsuario is not null
                            and (lower(usuario.nome) like lower(concat('%', :busca, '%'))
                                or lower(usuario.email) like lower(concat('%', :busca, '%'))
                                or lower(usuario.tipoUsuario.funcao) like lower(concat('%', :busca, '%')))
                        """)
        List<Usuario> buscar(@Param("busca") String busca);
}
