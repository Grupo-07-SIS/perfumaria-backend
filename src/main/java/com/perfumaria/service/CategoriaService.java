package com.perfumaria.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.perfumaria.dto.categoria.CategoriaRequestDTO;
import com.perfumaria.dto.categoria.CategoriaResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.CategoriaMapper;
import com.perfumaria.model.Categoria;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.ProdutoRepository;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listar() {
        return categoriaRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO buscarPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria nao encontrada"));
        return mapToResponse(categoria);
    }

    @Transactional
    public CategoriaResponseDTO criar(CategoriaRequestDTO request) {
        if (categoriaRepository.existsByNomeIgnoreCase(request.getNome())) {
            throw new DadosInvalidosException("Nome da categoria ja existe");
        }

        Categoria categoria = CategoriaMapper.toEntity(request);
        Categoria salva = categoriaRepository.save(categoria);
        return mapToResponse(salva);
    }

    @Transactional
    public CategoriaResponseDTO atualizar(Long id, CategoriaRequestDTO request) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria nao encontrada"));

        if (categoriaRepository.existsByNomeIgnoreCaseAndIdCategoriaNot(request.getNome(), id)) {
            throw new DadosInvalidosException("Nome da categoria ja existe");
        }

        categoria.setNome(request.getNome());
        Categoria salva = categoriaRepository.save(categoria);
        return mapToResponse(salva);
    }

    @Transactional
    public void remover(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Categoria nao encontrada");
        }
        categoriaRepository.deleteById(id);
    }

    private CategoriaResponseDTO mapToResponse(Categoria categoria) {
        int count = produtoRepository.countByCategoria_IdCategoria(categoria.getIdCategoria());
        return CategoriaMapper.toResponse(categoria, count);
    }
}
