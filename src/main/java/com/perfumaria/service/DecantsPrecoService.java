package com.perfumaria.service;

import com.perfumaria.dto.decantspreco.DecantsPrecoRequestDTO;
import com.perfumaria.dto.decantspreco.DecantsPrecoResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.DecantsPrecoMapper;
import com.perfumaria.model.DecantsPreco;
import com.perfumaria.model.Produto;
import com.perfumaria.repository.DecantsPrecoRepository;
import com.perfumaria.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DecantsPrecoService {

    @Autowired
    private DecantsPrecoRepository decantsPrecoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public Page<DecantsPrecoResponseDTO> listar(int page, int size, Long perfumeId) {
        return listar(page, size, perfumeId, null);
    }

    @Transactional(readOnly = true)
    public Page<DecantsPrecoResponseDTO> listar(int page, int size, Long perfumeId, String busca) {
        validarPaginacao(page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<DecantsPreco> registros;
        if (perfumeId != null) {
            registros = decantsPrecoRepository.findByPerfume_IdProduto(perfumeId, pageable);
        } else if (busca != null && !busca.isBlank()) {
            registros = decantsPrecoRepository.findByPerfume_NomeContainingIgnoreCase(busca.trim(), pageable);
        } else {
            registros = decantsPrecoRepository.findAll(pageable);
        }
        return registros.map(DecantsPrecoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public DecantsPrecoResponseDTO buscarPorId(Long id) {
        return DecantsPrecoMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public DecantsPrecoResponseDTO criar(DecantsPrecoRequestDTO request) {
        Produto perfume = buscarPerfume(request.getPerfumeId());
        validarProdutoParaDecant(perfume);
        if (decantsPrecoRepository.existsByPerfume_IdProduto(request.getPerfumeId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Perfume ja possui preco de decant");
        }
        return DecantsPrecoMapper.toResponse(decantsPrecoRepository.save(
                DecantsPrecoMapper.toEntity(request, perfume)));
    }

    @Transactional
    public DecantsPrecoResponseDTO atualizar(Long id, DecantsPrecoRequestDTO request) {
        DecantsPreco entity = buscarEntidade(id);
        Produto perfume = buscarPerfume(request.getPerfumeId());
        validarProdutoParaDecant(perfume);
        if (decantsPrecoRepository.existsByPerfume_IdProdutoAndIdNot(request.getPerfumeId(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Perfume ja possui preco de decant");
        }
        DecantsPrecoMapper.atualizarEntity(entity, request, perfume);
        return DecantsPrecoMapper.toResponse(decantsPrecoRepository.save(entity));
    }

    @Transactional
    public void remover(Long id) {
        if (!decantsPrecoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Preco de decant nao encontrado");
        }
        decantsPrecoRepository.deleteById(id);
    }

    private DecantsPreco buscarEntidade(Long id) {
        return decantsPrecoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Preco de decant nao encontrado"));
    }

    private Produto buscarPerfume(Long perfumeId) {
        return produtoRepository.findById(perfumeId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Perfume nao encontrado"));
    }

    private void validarProdutoParaDecant(Produto perfume) {
        if (perfume.getCategoria() == null || perfume.getCategoria().getNome() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Perfume sem categoria nao pode ter precificacao de decant");
        }
        if (!"Perfume".equalsIgnoreCase(perfume.getCategoria().getNome())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A precificacao de decant so pode ser vinculada a produtos da categoria Perfume");
        }
    }

    private void validarPaginacao(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new DadosInvalidosException("Paginacao invalida: page deve ser maior ou igual a 0 e size entre 1 e 100");
        }
    }
}