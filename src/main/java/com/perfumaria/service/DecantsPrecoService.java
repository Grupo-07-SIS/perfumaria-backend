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
import com.perfumaria.model.Organizacao;
import java.util.Optional;

@Service
public class DecantsPrecoService {

    @Autowired
    private DecantsPrecoRepository decantsPrecoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private OrganizacaoAutenticadaService organizacaoAutenticadaService;

    @Transactional(readOnly = true)
    public Page<DecantsPrecoResponseDTO> listar(int page, int size, Long perfumeId) {
        return listar(page, size, perfumeId, null);
    }

    @Transactional(readOnly = true)
    public Page<DecantsPrecoResponseDTO> listar(int page, int size, Long perfumeId, String busca) {
        validarPaginacao(page, size);
        Pageable pageable = PageRequest.of(page, size);
        String termo = perfumeId == null && busca != null && !busca.isBlank() ? busca.trim() : null;
        Optional<Organizacao> organizacao = organizacaoAtual();
        Page<DecantsPreco> registros = organizacao.isPresent()
                ? decantsPrecoRepository.buscarAtivosPorOrganizacao(
                        organizacao.get().getIdOrganizacao(), perfumeId, termo, pageable)
                : decantsPrecoRepository.buscarAtivos(perfumeId, termo, pageable);
        return registros.map(DecantsPrecoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public DecantsPrecoResponseDTO buscarPorId(Long id) {
        DecantsPreco entity = decantsPrecoRepository.findById(id)
                .filter(precos -> Integer.valueOf(1).equals(precos.getStatus())
                        && Integer.valueOf(1).equals(precos.getPerfume().getStatus()))
                .filter(precos -> pertenceAOrganizacao(precos.getPerfume(), organizacaoAtual().orElse(null)))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Preco de decant nao encontrado"));
        return DecantsPrecoMapper.toResponse(entity);
    }

    @Transactional
    public DecantsPrecoResponseDTO criar(DecantsPrecoRequestDTO request) {
        validarPrecos(request);
        Produto perfume = buscarPerfume(request.getPerfumeId());
        validarOrganizacao(perfume, organizacaoAtual().orElse(null));
        validarProdutoParaDecant(perfume);
        if (decantsPrecoRepository.existsByPerfume_IdProduto(request.getPerfumeId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Perfume ja possui preco de decant");
        }
        return DecantsPrecoMapper.toResponse(decantsPrecoRepository.save(
                DecantsPrecoMapper.toEntity(request, perfume)));
    }

    @Transactional
    public DecantsPrecoResponseDTO atualizar(Long id, DecantsPrecoRequestDTO request) {
        validarPrecos(request);
        DecantsPreco entity = buscarEntidade(id);
        validarOrganizacao(entity.getPerfume(), organizacaoAtual().orElse(null));
        if (!Integer.valueOf(1).equals(entity.getStatus())
                || !Integer.valueOf(1).equals(entity.getPerfume().getStatus())) {
            throw new DadosInvalidosException("Preco de decant inativo nao pode ser alterado ou reativado. Cadastre um novo produto");
        }
        Produto perfume = buscarPerfume(request.getPerfumeId());
        validarOrganizacao(perfume, organizacaoAtual().orElse(null));
        validarProdutoParaDecant(perfume);
        if (decantsPrecoRepository.existsByPerfume_IdProdutoAndIdNot(request.getPerfumeId(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Perfume ja possui preco de decant");
        }
        DecantsPrecoMapper.atualizarEntity(entity, request, perfume);
        return DecantsPrecoMapper.toResponse(decantsPrecoRepository.save(entity));
    }

    @Transactional
    public void remover(Long id) {
        DecantsPreco entity = buscarEntidade(id);
        validarOrganizacao(entity.getPerfume(), organizacaoAtual().orElse(null));
        entity.setStatus(0);
        decantsPrecoRepository.save(entity);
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
        if (!Integer.valueOf(1).equals(perfume.getStatus())) {
            throw new DadosInvalidosException("Produto inativo nao pode receber precos de decant. Cadastre um novo produto");
        }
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

    private Optional<Organizacao> organizacaoAtual() {
        return organizacaoAutenticadaService == null
                ? Optional.empty()
                : Optional.ofNullable(organizacaoAutenticadaService.obterSeAutenticado())
                        .orElseGet(Optional::empty);
    }

    private boolean pertenceAOrganizacao(Produto produto, Organizacao organizacao) {
        return organizacao == null || produto != null && produto.getOrganizacao() != null
                && organizacao.getIdOrganizacao().equals(produto.getOrganizacao().getIdOrganizacao());
    }

    private void validarOrganizacao(Produto produto, Organizacao organizacao) {
        if (!pertenceAOrganizacao(produto, organizacao)) {
            throw new RecursoNaoEncontradoException("Produto nao encontrado");
        }
    }

    private void validarPrecos(DecantsPrecoRequestDTO request) {
        if (request.getPreco2ml() != null && request.getPreco2ml().signum() < 0
                || request.getPreco3ml() != null && request.getPreco3ml().signum() < 0
                || request.getPreco5ml() != null && request.getPreco5ml().signum() < 0
                || request.getPreco10ml() != null && request.getPreco10ml().signum() < 0) {
            throw new DadosInvalidosException("Precos devem ser maiores ou iguais a zero");
        }
    }
}