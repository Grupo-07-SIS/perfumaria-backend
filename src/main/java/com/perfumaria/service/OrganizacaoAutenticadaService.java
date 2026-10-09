package com.perfumaria.service;

import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.UsuarioRepository;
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
}
