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
        String termo = produtoId == null && busca != null && !busca.isBlank() ? busca.trim() : null;
        Page<BodySplashPreco> registros = bodySplashPrecoRepository.buscarAtivos(produtoId, termo, pageable);
        return registros.map(BodySplashPrecoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public BodySplashPrecoResponseDTO buscarPorId(Long id) {
        BodySplashPreco entity = bodySplashPrecoRepository.findById(id)
                .filter(precos -> Integer.valueOf(1).equals(precos.getStatus())
                        && Integer.valueOf(1).equals(precos.getProduto().getStatus()))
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

        if (!Integer.valueOf(1).equals(entity.getStatus())
                || !Integer.valueOf(1).equals(entity.getProduto().getStatus())) {
            throw new DadosInvalidosException("Preco de body splash inativo nao pode ser alterado ou reativado. Cadastre um novo produto");
        }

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
        BodySplashPreco entity = bodySplashPrecoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Preco de body splash nao encontrado"));
        entity.setStatus(0);
        bodySplashPrecoRepository.save(entity);
    }

    private void validarProdutoParaBodySplash(Produto produto) {
        if (!Integer.valueOf(1).equals(produto.getStatus())) {
            throw new DadosInvalidosException("Produto inativo nao pode receber precos de body splash. Cadastre um novo produto");
        }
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
