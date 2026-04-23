package com.perfumaria.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorResponseDTO;
import com.perfumaria.mapper.EnderecoMapper;
import com.perfumaria.mapper.FornecedorMapper;
import com.perfumaria.model.Fornecedor;
import com.perfumaria.model.Organizacao;
import com.perfumaria.repository.FornecedorRepository;
import com.perfumaria.repository.OrganizacaoRepository;

@Service
public class FornecedorService {

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private OrganizacaoRepository organizacaoRepository;

    @Transactional(readOnly = true)
    public List<FornecedorResponseDTO> listar() {
        return fornecedorRepository.findAll().stream()
                .map(FornecedorMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FornecedorResponseDTO buscarPorId(Long id) {
        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fornecedor nao encontrado"));
        return FornecedorMapper.toResponse(fornecedor);
    }

    @Transactional
    public FornecedorResponseDTO criar(FornecedorRequestDTO request) {
        validarRequest(request);

        if (request.getEmail() != null && fornecedorRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email do fornecedor ja cadastrado");
        }

        Organizacao organizacao = resolverOrganizacao(request.getFkOrganizacao());

        Fornecedor fornecedor = FornecedorMapper.toEntity(request, organizacao);
        Fornecedor salvo = fornecedorRepository.save(fornecedor);
        return FornecedorMapper.toResponse(salvo);
    }

    @Transactional
    public FornecedorResponseDTO atualizar(Long id, FornecedorRequestDTO request) {
        validarRequest(request);

        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fornecedor nao encontrado"));

        if (request.getEmail() != null
                && fornecedorRepository.existsByEmailAndIdFornecedorNot(request.getEmail(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email do fornecedor ja cadastrado");
        }

        Organizacao organizacao = resolverOrganizacao(request.getFkOrganizacao());

        fornecedor.setNome(request.getNome());
        fornecedor.setNumero(request.getNumero());
        fornecedor.setEmail(request.getEmail());
        fornecedor.setOrganizacao(organizacao);

        if (request.getEndereco() == null) {
            fornecedor.setEndereco(null);
        } else if (fornecedor.getEndereco() == null) {
            fornecedor.setEndereco(EnderecoMapper.toEntity(request.getEndereco()));
        } else {
            EnderecoMapper.updateEntity(request.getEndereco(), fornecedor.getEndereco());
        }

        Fornecedor salvo = fornecedorRepository.save(fornecedor);
        return FornecedorMapper.toResponse(salvo);
    }

    @Transactional
    public void remover(Long id) {
        if (!fornecedorRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fornecedor nao encontrado");
        }
        fornecedorRepository.deleteById(id);
    }

    private void validarRequest(FornecedorRequestDTO request) {
        if (request == null
                || request.getNome() == null || request.getNome().isBlank()
                || request.getFkOrganizacao() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nome e organizacao sao obrigatorios");
        }
    }

    private Organizacao resolverOrganizacao(Long idOrganizacao) {
        return organizacaoRepository.findById(idOrganizacao)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Organizacao informada nao existe"));
    }
}
