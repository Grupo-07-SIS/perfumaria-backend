package com.perfumaria.service;

import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoRequestDTO;
import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.BodySplashPrecoMapper;
import com.perfumaria.model.BodySplashPreco;
import com.perfumaria.model.Produto;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BodySplashPrecoService {

    @Autowired
    private BodySplashPrecoRepository bodySplashPrecoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public Page<BodySplashPrecoResponseDTO> listar(int page, int size, Long produtoId) {
        return listar(page, size, produtoId, null);
    }

    @Transactional(readOnly = true)
    public Page<BodySplashPrecoResponseDTO> listar(int page, int size, Long produtoId, String busca) {
        validarPaginacao(page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<BodySplashPreco> registros;
        if (produtoId != null) {
            registros = bodySplashPrecoRepository.findByProduto_IdProduto(produtoId, pageable);
        } else if (busca != null && !busca.isBlank()) {
            registros = bodySplashPrecoRepository.findByProduto_NomeContainingIgnoreCase(busca.trim(), pageable);
        } else {
            registros = bodySplashPrecoRepository.findAll(pageable);
        }
        return registros.map(BodySplashPrecoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public BodySplashPrecoResponseDTO buscarPorId(Long id) {
        BodySplashPreco entity = bodySplashPrecoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Preco de body splash nao encontrado"));
        return BodySplashPrecoMapper.toResponse(entity);
    }

    @Transactional
    public BodySplashPrecoResponseDTO criar(BodySplashPrecoRequestDTO request) {
        Produto produto = produtoRepository.findById(request.getProdutoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));

        validarProdutoParaBodySplash(produto);
        if (bodySplashPrecoRepository.existsByProduto_IdProduto(request.getProdutoId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto ja possui preco de body splash");
        }

        BodySplashPreco entity = BodySplashPrecoMapper.toEntity(request, produto);
        BodySplashPreco salvo = bodySplashPrecoRepository.save(entity);
        return BodySplashPrecoMapper.toResponse(salvo);
    }

    @Transactional
    public BodySplashPrecoResponseDTO atualizar(Long id, BodySplashPrecoRequestDTO request) {
        BodySplashPreco entity = bodySplashPrecoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Preco de body splash nao encontrado"));

        Produto produto = produtoRepository.findById(request.getProdutoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));

        validarProdutoParaBodySplash(produto);
        if (bodySplashPrecoRepository.existsByProduto_IdProdutoAndIdNot(request.getProdutoId(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto ja possui preco de body splash");
        }

        BodySplashPrecoMapper.atualizarEntity(entity, request, produto);
        BodySplashPreco salvo = bodySplashPrecoRepository.save(entity);
        return BodySplashPrecoMapper.toResponse(salvo);
    }

    @Transactional
    public void remover(Long id) {
        if (!bodySplashPrecoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Preco de body splash nao encontrado");
        }
        bodySplashPrecoRepository.deleteById(id);
    }

    private void validarProdutoParaBodySplash(Produto produto) {
        if (produto.getCategoria() == null || produto.getCategoria().getNome() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produto sem categoria nao pode ter precificacao de body splash");
        }
        if (!"Body Splash".equalsIgnoreCase(produto.getCategoria().getNome())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A precificacao de body splash so pode ser vinculada a produtos da categoria Body Splash");
        }
    }

    private void validarPaginacao(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new DadosInvalidosException("Paginacao invalida: page deve ser maior ou igual a 0 e size entre 1 e 100");
        }
    }
}
