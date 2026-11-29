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
        Optional<DecantsPreco> existente = decantsPrecoRepository.findByPerfume_IdProduto(request.getPerfumeId());
        if (existente.filter(precos -> Integer.valueOf(1).equals(precos.getStatus())).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Perfume ja possui preco de decant");
        }
        // Precos removidos ficam inativos e o perfume so pode ter um registro: reaproveita o inativo.
        DecantsPreco entity = existente.orElseGet(() -> DecantsPrecoMapper.toEntity(request, perfume));
        DecantsPrecoMapper.atualizarEntity(entity, request, perfume);
        entity.setStatus(1);
        return DecantsPrecoMapper.toResponse(decantsPrecoRepository.save(entity));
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
        if (perfume.getTipoProduto() == null
                || !"PERFUME".equalsIgnoreCase(perfume.getTipoProduto().getCodigo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A precificacao de decant so pode ser vinculada a produtos do tipo PERFUME");
        }
    }

    private void validarPaginacao(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new DadosInvalidosException("Paginacao invalida: page deve ser maior ou igual a 0 e size entre 1 e 100");
        }
    }

    private Optional<Organizacao> organizacaoAtual() {
        return organizacaoAutenticadaService.obterSeAutenticado();
    }

    private boolean pertenceAOrganizacao(Produto produto, Organizacao organizacao) {
        return OrganizacaoAutenticadaService.pertence(produto == null ? null : produto.getOrganizacao(), organizacao);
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
