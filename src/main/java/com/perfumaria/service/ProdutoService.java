package com.perfumaria.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.produto.ProdutoSelectDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.ProdutoMapper;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Produto;
import com.perfumaria.model.TipoProduto;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.DecantsPrecoRepository;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.TipoProdutoRepository;

@Service
public class ProdutoService {

    private static final Map<String, String> CAMPOS_ORDENACAO = Map.of(
            "nome", "nome",
            "marca", "marca",
            "categoriaNome", "categoria.nome",
            "volume", "volume",
            "precoCompra", "precoPago",
            "margem", "margem",
            "precoVenda", "precoVenda",
            "dataCadastro", "dataCadastro",
            "estoqueAtual", "estoqueAtual");

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private TipoProdutoRepository tipoProdutoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private OrganizacaoAutenticadaService organizacaoAutenticadaService;

    @Autowired
    private DecantsPrecoRepository decantsPrecoRepository;

    @Autowired
    private BodySplashPrecoRepository bodySplashPrecoRepository;

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listar() {
        Optional<Organizacao> organizacao = organizacaoAtual();
        return produtoRepository.findAll().stream()
                .filter(produto -> pertenceAOrganizacao(produto, organizacao.orElse(null)))
                .filter(produto -> Integer.valueOf(1).equals(produto.getStatus()))
                .map(ProdutoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> listar(int page, int size, Integer status, String marca,
            String nome, Long categoriaId, String ordenacao) {
        return listar(page, size, status, marca, nome, categoriaId, ordenacao, null, null);
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> listar(int page, int size, Integer status, String marca,
            String nome, Long categoriaId, String ordenacao, Integer estoqueMin, Integer estoqueMax) {
        return listar(page, size, status, marca, nome, categoriaId, ordenacao, estoqueMin, estoqueMax, null);
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> listar(int page, int size, Integer status, String marca,
            String nome, Long categoriaId, String ordenacao, Integer estoqueMin, Integer estoqueMax,
            String tipoProduto) {
        validarPaginacao(page, size);
        if ((estoqueMin != null && estoqueMin < 0) || (estoqueMax != null && estoqueMax < 0)
                || (estoqueMin != null && estoqueMax != null && estoqueMin > estoqueMax)) {
            throw new DadosInvalidosException("Intervalo de estoque invalido");
        }
        Sort sort = resolverOrdenacao(ordenacao);
        Specification<Produto> filtros = Specification.where(null);
        Optional<Organizacao> organizacao = organizacaoAtual();
        if (organizacao.isPresent()) {
            Long organizacaoId = organizacao.get().getIdOrganizacao();
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("organizacao").get("idOrganizacao"), organizacaoId));
        }

        int statusFiltro = status == null ? 1 : status;
        filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), statusFiltro));
        if (marca != null && !marca.isBlank()) {
            String termo = "%" + marca.trim().toLowerCase() + "%";
            filtros = filtros.and((root, query, cb) -> cb.like(cb.lower(root.get("marca")), termo));
        }
        if (nome != null && !nome.isBlank()) {
            String termo = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), termo));
        }
        if (categoriaId != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("categoria").get("idCategoria"), categoriaId));
        }
        if (tipoProduto != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("tipoProduto").get("codigo")), tipoProduto.trim().toLowerCase()));
        }
        if (estoqueMin != null) {
            filtros = filtros.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("estoqueAtual"), estoqueMin));
        }
        if (estoqueMax != null) {
            filtros = filtros.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("estoqueAtual"), estoqueMax));
        }

        return produtoRepository.findAll(filtros, PageRequest.of(page, size, sort))
                .map(ProdutoMapper::toResponse);
    }

    private void validarPaginacao(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new DadosInvalidosException("Paginacao invalida: page deve ser maior ou igual a 0 e size entre 1 e 100");
        }
    }

    @Transactional(readOnly = true)
    public List<Long> listarCategoriasAtivasPorTipo(String tipoProduto) {
        if (tipoProduto == null || tipoProduto.isBlank()) {
            throw new DadosInvalidosException("Parametro tipoProduto e obrigatorio");
        }
        Long organizacaoId = organizacaoAutenticadaService.obter().getIdOrganizacao();
        return produtoRepository.buscarCategoriasAtivasPorTipo(organizacaoId, tipoProduto.trim());
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));
        validarOrganizacao(produto, organizacaoAtual().orElse(null));
        return ProdutoMapper.toResponse(produto);
    }

    @Transactional
    public ProdutoResponseDTO criar(ProdutoRequestDTO request) {
        Categoria categoria = resolverCategoria(request.getFkCategoria());
        Organizacao organizacao = organizacaoAutenticadaService.obter();

        Produto produto = ProdutoMapper.toEntity(request, categoria, organizacao);
        produto.setTipoProduto(resolverTipoProduto(request.getTipoProduto()));

        Produto salvo = produtoRepository.save(produto);
        return ProdutoMapper.toResponse(salvo);
    }

    @Transactional
    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO request) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));
        validarOrganizacao(produto, organizacaoAtual().orElse(null));

        if (!Integer.valueOf(1).equals(produto.getStatus())) {
            throw new DadosInvalidosException("Produto inativo nao pode ser alterado ou reativado. Cadastre um novo produto");
        }

        Categoria categoria = resolverCategoria(request.getFkCategoria());
        TipoProduto tipoProduto = request.getTipoProduto() == null
                ? produto.getTipoProduto()
                : resolverTipoProduto(request.getTipoProduto());

        produto.setNome(request.getNome());
        produto.setMarca(request.getMarca());
        produto.setPrecoVenda(request.getPrecoVenda());
        produto.setPrecoPago(request.getPrecoCompra());
        produto.setVolume(request.getVolume());
        produto.setGenero(request.getGenero());
        produto.setMedida(request.getMedida());
        produto.setEstoqueAtual(request.getEstoqueAtual() == null ? 0 : request.getEstoqueAtual());
        produto.setCategoria(categoria);
        produto.setTipoProduto(tipoProduto);

        Produto salvo = produtoRepository.save(produto);
        return ProdutoMapper.toResponse(salvo);
    }

    private TipoProduto resolverTipoProduto(String codigo) {
        String codigoResolvido = codigo == null || codigo.isBlank() ? "PERFUME" : codigo.trim();
        if (!"PERFUME".equalsIgnoreCase(codigoResolvido) && !"BODY_SPLASH".equalsIgnoreCase(codigoResolvido)) {
            throw new DadosInvalidosException("Tipo de produto invalido: " + codigoResolvido);
        }
        return tipoProdutoRepository.findByCodigoIgnoreCase(codigoResolvido)
                .orElseThrow(() -> new DadosInvalidosException("Tipo de produto invalido: " + codigoResolvido));
    }

    @Transactional
    public void remover(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));
        validarOrganizacao(produto, organizacaoAtual().orElse(null));
        produto.setStatus(0);
        produtoRepository.save(produto);

        // Use os vinculos existentes, mesmo se a categoria tiver sido alterada.
        decantsPrecoRepository.findByPerfume_IdProduto(id).ifPresent(precos -> {
            precos.setStatus(0);
            decantsPrecoRepository.save(precos);
        });
        bodySplashPrecoRepository.findByProduto_IdProduto(id).ifPresent(precos -> {
            precos.setStatus(0);
            bodySplashPrecoRepository.save(precos);
        });
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("Parametro nome e obrigatorio");
        }
        Organizacao organizacao = organizacaoAtual().orElse(null);
        return produtoRepository.findByNomeContainingIgnoreCase(nome).stream()
                .filter(produto -> pertenceAOrganizacao(produto, organizacao))
                .filter(produto -> Integer.valueOf(1).equals(produto.getStatus()))
                .map(ProdutoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoSelectDTO> buscarPorCategoriaNome(String nomeCategoria) {
        if (nomeCategoria == null || nomeCategoria.isBlank()) {
            throw new DadosInvalidosException("Parametro categoria e obrigatorio");
        }

        String categoriaNormalizada = nomeCategoria.trim();
        Categoria categoria = categoriaRepository.findByNomeIgnoreCase(categoriaNormalizada)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria nao encontrada: " + categoriaNormalizada));

        Organizacao organizacao = organizacaoAtual().orElse(null);
        return produtoRepository.findByCategoria_NomeIgnoreCaseOrderByNomeAsc(categoria.getNome())
                .stream()
                .filter(produto -> pertenceAOrganizacao(produto, organizacao))
                .filter(produto -> Integer.valueOf(1).equals(produto.getStatus()))
                .map(ProdutoMapper::toSelectDTO)
                .toList();
    }

    private Categoria resolverCategoria(Long idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new DadosInvalidosException("Categoria informada nao existe"));
    }

    private Sort resolverOrdenacao(String ordenacao) {
        String[] partes = ordenacao == null ? new String[0] : ordenacao.split(",", -1);
        String campoInformado = partes.length > 0 && !partes[0].isBlank() ? partes[0].trim() : "nome";
        String campo = CAMPOS_ORDENACAO.get(campoInformado);
        if (campo == null || partes.length > 2) {
            throw new DadosInvalidosException("Ordenacao invalida");
        }

        Sort.Direction direcao = Sort.Direction.ASC;
        if (partes.length == 2 && !partes[1].isBlank()) {
            try {
                direcao = Sort.Direction.fromString(partes[1].trim());
            } catch (IllegalArgumentException ex) {
                throw new DadosInvalidosException("Direcao de ordenacao invalida");
            }
        }
        return Sort.by(direcao, campo).and(Sort.by("idProduto"));
    }

    private Optional<Organizacao> organizacaoAtual() {
        return organizacaoAutenticadaService.obterSeAutenticado();
    }

    private boolean pertenceAOrganizacao(Produto produto, Organizacao organizacao) {
        return OrganizacaoAutenticadaService.pertence(produto.getOrganizacao(), organizacao);
    }

    private void validarOrganizacao(Produto produto, Organizacao organizacao) {
        if (!pertenceAOrganizacao(produto, organizacao)) {
            throw new RecursoNaoEncontradoException("Produto nao encontrado");
        }
    }
}
