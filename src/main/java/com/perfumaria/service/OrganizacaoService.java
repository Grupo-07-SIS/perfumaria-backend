package com.perfumaria.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.perfumaria.dto.organizacao.OrganizacaoRequestDTO;
import com.perfumaria.dto.organizacao.OrganizacaoResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.OrganizacaoMapper;
import com.perfumaria.model.Organizacao;
import com.perfumaria.repository.OrganizacaoRepository;

@Service
public class OrganizacaoService {

    @Autowired
    private OrganizacaoRepository organizacaoRepository;

    @Transactional(readOnly = true)
    public OrganizacaoResponseDTO buscarPorId(Long id) {
        Organizacao organizacao = organizacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Organizacao nao encontrada"));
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

        organizacao.setLimite(request.getLimite());
        Organizacao salva = organizacaoRepository.save(organizacao);
        return OrganizacaoMapper.toResponse(salva);
    }
}
