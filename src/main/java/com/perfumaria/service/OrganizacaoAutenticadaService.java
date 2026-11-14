package com.perfumaria.service;

import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.UsuarioRepository;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class OrganizacaoAutenticadaService {
    private final UsuarioRepository usuarioRepository;

    public OrganizacaoAutenticadaService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Organizacao obter() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new DadosInvalidosException("Usuario nao autenticado");
        }
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new DadosInvalidosException("Usuario autenticado nao encontrado"));
        if (usuario.getOrganizacao() == null) {
            throw new DadosInvalidosException("Usuario sem organizacao");
        }
        return usuario.getOrganizacao();
    }

    /**
     * Retorna a organização quando há uma identidade autenticada no contexto.
     * Mantém chamadas internas/legadas sem contexto de segurança compatíveis;
     * rotas HTTP continuam protegidas pela configuração do Spring Security.
     */
    public Optional<Organizacao> obterSeAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null || authentication.getName().isBlank()
                || "anonymousUser".equals(authentication.getName())) {
            return Optional.empty();
        }
        return Optional.of(obter());
    }

    /** Sem organização atual (sem contexto de segurança) não há filtro de tenant. */
    public static boolean pertence(Organizacao doRecurso, Organizacao atual) {
        return atual == null || doRecurso != null
                && atual.getIdOrganizacao().equals(doRecurso.getIdOrganizacao());
    }
}
