package com.perfumaria.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.TelefoneDuplicadoException;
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

    @Autowired
    private OrganizacaoAutenticadaService organizacaoAutenticadaService;

    @Transactional(readOnly = true)
    public List<FornecedorResponseDTO> listar(String nome) {
        return listar(nome, null);
    }

    @Transactional(readOnly = true)
    public List<FornecedorResponseDTO> listar(String nome, String busca) {
        Organizacao organizacao = organizacaoAtual().orElse(null);
        List<Fornecedor> fornecedores;
        if (busca != null && !busca.isBlank()) {
            fornecedores = fornecedorRepository.buscar(busca.trim());
        } else if (nome != null && !nome.isBlank()) {
            fornecedores = fornecedorRepository.findAllByNomeContainingIgnoreCase(nome.trim());
        } else {
            fornecedores = fornecedorRepository.findAll();
        }

        return fornecedores.stream()
                .filter(fornecedor -> pertenceAOrganizacao(fornecedor, organizacao))
                .map(FornecedorMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FornecedorResponseDTO buscarPorId(Long id) {
        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor nao encontrado"));
        validarOrganizacao(fornecedor, organizacaoAtual().orElse(null));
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
        if (request.getTelefone() != null && fornecedorRepository.existsByTelefone(request.getTelefone())) {
            throw new TelefoneDuplicadoException("Telefone do fornecedor ja cadastrado");
        }

        Organizacao organizacao = resolverOrganizacao(request.getFkOrganizacao());

        Fornecedor fornecedor = FornecedorMapper.toEntity(request, organizacao);
        Fornecedor salvo = fornecedorRepository.save(fornecedor);
        return FornecedorMapper.toResponse(salvo);
    }

    @Transactional
    public FornecedorResponseDTO atualizar(Long id, FornecedorRequestDTO request) {
        Optional<Organizacao> organizacaoAutenticada = organizacaoAtual();
        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor nao encontrado"));
        validarOrganizacao(fornecedor, organizacaoAutenticada.orElse(null));

        if (request.getEmail() != null
                && fornecedorRepository.existsByEmailAndIdFornecedorNot(request.getEmail(), id)) {
            throw new EmailDuplicadoException("Email do fornecedor ja cadastrado");
        }
        if (fornecedorRepository.existsByCnpjAndIdFornecedorNot(request.getCnpj(), id)) {
            throw new DadosInvalidosException("CNPJ do fornecedor ja cadastrado");
        }
        if (request.getTelefone() != null
                && fornecedorRepository.existsByTelefoneAndIdFornecedorNot(request.getTelefone(), id)) {
            throw new TelefoneDuplicadoException("Telefone do fornecedor ja cadastrado");
        }

        Organizacao organizacao = resolverOrganizacao(request.getFkOrganizacao(), organizacaoAutenticada);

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
        Fornecedor fornecedor = fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor nao encontrado"));
        validarOrganizacao(fornecedor, organizacaoAtual().orElse(null));
        fornecedorRepository.delete(fornecedor);
    }

    private Organizacao resolverOrganizacao(Long idOrganizacao) {
        return resolverOrganizacao(idOrganizacao, organizacaoAtual());
    }

    private Organizacao resolverOrganizacao(Long idOrganizacao, Optional<Organizacao> autenticada) {
        if (autenticada.isPresent()) return autenticada.get();
        if (idOrganizacao == null) {
            throw new DadosInvalidosException("Organizacao nao informada");
        }
        return organizacaoRepository.findById(idOrganizacao)
                .orElseThrow(() -> new DadosInvalidosException("Organizacao informada nao existe"));
    }

    private Optional<Organizacao> organizacaoAtual() {
        if (organizacaoAutenticadaService != null) {
            return organizacaoAutenticadaService.obterSeAutenticado();
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) return Optional.empty();
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new DadosInvalidosException("Usuario autenticado nao encontrado"));
        if (usuario.getOrganizacao() == null) {
            throw new DadosInvalidosException("Usuario autenticado nao possui organizacao");
        }
        return Optional.of(usuario.getOrganizacao());
    }

    private boolean pertenceAOrganizacao(Fornecedor fornecedor, Organizacao organizacao) {
        return organizacao == null || fornecedor.getOrganizacao() != null
                && organizacao.getIdOrganizacao().equals(fornecedor.getOrganizacao().getIdOrganizacao());
    }

    private void validarOrganizacao(Fornecedor fornecedor, Organizacao organizacao) {
        if (!pertenceAOrganizacao(fornecedor, organizacao)) {
            throw new RecursoNaoEncontradoException("Fornecedor nao encontrado");
        }
    }
}
