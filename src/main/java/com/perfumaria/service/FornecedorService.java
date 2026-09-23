package com.perfumaria.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.EnderecoMapper;
import com.perfumaria.mapper.FornecedorMapper;
import com.perfumaria.model.Fornecedor;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.FornecedorRepository;
import com.perfumaria.repository.OrganizacaoRepository;
import com.perfumaria.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class FornecedorService {

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private OrganizacaoRepository organizacaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<FornecedorResponseDTO> listar(String nome) {
        return listar(nome, null);
    }

    @Transactional(readOnly = true)
    public List<FornecedorResponseDTO> listar(String nome, String busca) {
        List<Fornecedor> fornecedores;
        if (busca != null && !busca.isBlank()) {
            fornecedores = fornecedorRepository.buscar(busca.trim());
        } else if (nome != null && !nome.isBlank()) {
            fornecedores = fornecedorRepository.findAllByNomeContainingIgnoreCase(nome.trim());
        } else {
            fornecedores = fornecedorRepository.findAll();
        }

        return fornecedores.stream()
                .map(FornecedorMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FornecedorResponseDTO buscarPorId(Long id) {
        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor nao encontrado"));
        return FornecedorMapper.toResponse(fornecedor);
    }

    @Transactional
    public FornecedorResponseDTO criar(FornecedorRequestDTO request) {
        if (fornecedorRepository.existsByCnpj(request.getCnpj())) {
            throw new DadosInvalidosException("CNPJ do fornecedor ja cadastrado");
        }
        if (request.getEmail() != null && fornecedorRepository.existsByEmail(request.getEmail())) {
            throw new EmailDuplicadoException("Email do fornecedor ja cadastrado");
        }

        Organizacao organizacao = resolverOrganizacao(request.getFkOrganizacao());

        Fornecedor fornecedor = FornecedorMapper.toEntity(request, organizacao);
        Fornecedor salvo = fornecedorRepository.save(fornecedor);
        return FornecedorMapper.toResponse(salvo);
    }

    @Transactional
    public FornecedorResponseDTO atualizar(Long id, FornecedorRequestDTO request) {
        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor nao encontrado"));

        if (request.getEmail() != null
                && fornecedorRepository.existsByEmailAndIdFornecedorNot(request.getEmail(), id)) {
            throw new EmailDuplicadoException("Email do fornecedor ja cadastrado");
        }
        if (fornecedorRepository.existsByCnpjAndIdFornecedorNot(request.getCnpj(), id)) {
            throw new DadosInvalidosException("CNPJ do fornecedor ja cadastrado");
        }

        Organizacao organizacao = resolverOrganizacao(request.getFkOrganizacao());

        fornecedor.setNome(request.getNome());
        fornecedor.setCnpj(request.getCnpj());
        fornecedor.setTelefone(request.getTelefone());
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
            throw new RecursoNaoEncontradoException("Fornecedor nao encontrado");
        }
        fornecedorRepository.deleteById(id);
    }

    private Organizacao resolverOrganizacao(Long idOrganizacao) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !"anonymousUser".equals(authentication.getName())) {
            Usuario usuario = usuarioRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new DadosInvalidosException("Usuario autenticado nao encontrado"));
            if (usuario.getOrganizacao() == null) {
                throw new DadosInvalidosException("Usuario autenticado nao possui organizacao");
            }
            return usuario.getOrganizacao();
        }
        if (idOrganizacao == null) {
            throw new DadosInvalidosException("Organizacao nao informada");
        }
        return organizacaoRepository.findById(idOrganizacao)
                .orElseThrow(() -> new DadosInvalidosException("Organizacao informada nao existe"));
    }
}
