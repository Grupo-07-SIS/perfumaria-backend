package com.perfumaria.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.ProdutoMapper;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Produto;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.UsuarioRepository;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listar() {
        return produtoRepository.findAll().stream()
                .map(ProdutoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));
        return ProdutoMapper.toResponse(produto);
    }

    @Transactional
    public ProdutoResponseDTO criar(ProdutoRequestDTO request) {
        Categoria categoria = resolverCategoria(request.getFkCategoria());
        Organizacao organizacao = obterOrganizacaoDoUsuarioAutenticado();

        Produto produto = ProdutoMapper.toEntity(request, categoria, organizacao);
        
        Produto salvo = produtoRepository.save(produto);
        return ProdutoMapper.toResponse(salvo);
    }

    @Transactional
    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO request) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));

        Categoria categoria = resolverCategoria(request.getFkCategoria());

        produto.setNome(request.getNome());
        produto.setMarca(request.getMarca());
        produto.setPrecoVenda(request.getPrecoVenda());
        produto.setPrecoPago(request.getPrecoCompra());
        produto.setVolume(request.getVolume());
        produto.setCategoria(categoria);

        Produto salvo = produtoRepository.save(produto);
        return ProdutoMapper.toResponse(salvo);
    }

    @Transactional
    public void remover(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Produto nao encontrado");
        }
        produtoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("Parametro nome e obrigatorio");
        }
        return produtoRepository.findByNomeContainingIgnoreCase(nome).stream()
                .map(ProdutoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> filtrarPorCategoria(Long idCategoria) {
        return produtoRepository.findByCategoria_IdCategoria(idCategoria).stream()
                .map(ProdutoMapper::toResponse)
                .toList();
    }

    private Categoria resolverCategoria(Long idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new DadosInvalidosException("Categoria informada nao existe"));
    }

    private Organizacao obterOrganizacaoDoUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new DadosInvalidosException("Usuario nao autenticado");
        }
        Usuario usuario = usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new DadosInvalidosException("Usuario autenticado nao encontrado"));
        Organizacao org = usuario.getOrganizacao();
        if (org == null) {
            throw new DadosInvalidosException("Usuario autenticado nao possui organizacao");
        }
        return org;
    }
}
