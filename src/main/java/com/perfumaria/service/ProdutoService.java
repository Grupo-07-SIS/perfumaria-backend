package com.perfumaria.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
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
import com.perfumaria.model.Genero;
import com.perfumaria.model.Medida;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Produto;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.UsuarioRepository;

@Service
public class ProdutoService {

    private static final List<String> CAMPOS_ORDENACAO_PERMITIDOS = List.of(
            "idProduto", "nome", "marca", "precoVenda", "dataCadastro", "estoqueAtual", "status");

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> listar(int page, int size, String nome, Long categoriaId, Integer status,
                                            String marca, Genero genero, Medida medida, String sort) {
        Pageable pageable = construirPageable(page, size, sort);

        Specification<Produto> spec = Specification.where(null);

        if (nome != null && !nome.isBlank()) {
            String termo = "%" + nome.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), termo));
        }
        if (categoriaId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("categoria").get("idCategoria"), categoriaId));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (marca != null && !marca.isBlank()) {
            String termoMarca = "%" + marca.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("marca")), termoMarca));
        }
        if (genero != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("genero"), genero));
        }
        if (medida != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("medida"), medida));
        }

        Page<Produto> resultado = produtoRepository.findAll(spec, pageable);
        List<ProdutoResponseDTO> conteudo = resultado.getContent().stream()
                .map(ProdutoMapper::toResponse)
                .toList();

        return new PageImpl<>(conteudo, pageable, resultado.getTotalElements());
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
        produto.setGenero(request.getGenero());
        produto.setMedida(request.getMedida());
        produto.setEstoqueAtual(request.getEstoqueAtual() != null ? request.getEstoqueAtual() : 0);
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

    private Pageable construirPageable(int page, int size, String sort) {
        int pagina = Math.max(page, 0);
        int tamanho = size <= 0 ? 20 : Math.min(size, 100);

        if (sort == null || sort.isBlank()) {
            return PageRequest.of(pagina, tamanho, Sort.by(Sort.Direction.DESC, "idProduto"));
        }

        String[] partes = sort.split(",");
        String campo = partes[0].trim();
        String direcao = partes.length > 1 ? partes[1].trim() : "asc";

        if (!CAMPOS_ORDENACAO_PERMITIDOS.contains(campo)) {
            throw new DadosInvalidosException("Campo de ordenacao invalido: " + campo);
        }

        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(direcao);
        } catch (IllegalArgumentException ex) {
            throw new DadosInvalidosException("Direcao de ordenacao invalida: " + direcao);
        }

        return PageRequest.of(pagina, tamanho, Sort.by(direction, campo));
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
