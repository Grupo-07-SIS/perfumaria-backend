package com.perfumaria.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.perfumaria.dto.organizacao.OrganizacaoRequestDTO;
import com.perfumaria.dto.organizacao.OrganizacaoResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.OrganizacaoMapper;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.OrganizacaoRepository;
import com.perfumaria.repository.UsuarioRepository;

@Service
public class OrganizacaoService {

    @Autowired
    private OrganizacaoRepository organizacaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public OrganizacaoResponseDTO buscarPorId(Long id) {
        Organizacao organizacao = organizacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Organizacao nao encontrada"));
        validarEscopoOrganizacao(organizacao);
        return OrganizacaoMapper.toResponse(organizacao);
    }

    @Transactional
    public OrganizacaoResponseDTO atualizarLimite(Long id, OrganizacaoRequestDTO request) {
        if (request == null || request.getLimite() == null) {
            throw new DadosInvalidosException("O limite e obrigatorio");
        }
        if (request.getLimite() <= 0) {
            throw new DadosInvalidosException("O limite deve ser um valor positivo");
        }

        Organizacao organizacao = organizacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Organizacao nao encontrada"));
        validarEscopoOrganizacao(organizacao);

        organizacao.setLimite(request.getLimite());
        Organizacao salva = organizacaoRepository.save(organizacao);
        return OrganizacaoMapper.toResponse(salva);
    }

    private void validarEscopoOrganizacao(Organizacao organizacao) {
        Usuario usuarioLogado = usuarioLogado();
        if (usuarioLogado == null || usuarioLogado.getOrganizacao() == null) {
            return;
        }
        if (!usuarioLogado.getOrganizacao().getIdOrganizacao().equals(organizacao.getIdOrganizacao())) {
            throw new AccessDeniedException("Acesso negado para a organização solicitada");
        }
    }

    private Usuario usuarioLogado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName()) || authentication.getName().isBlank()) {
            return null;
        }
        return usuarioRepository.findByEmail(authentication.getName()).orElse(null);
    }
}
