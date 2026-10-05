package com.perfumaria.service;

import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.venda.ItemVendaRequestDTO;
import com.perfumaria.dto.venda.VendaPatchRequestDTO;
import com.perfumaria.dto.venda.VendaRequestDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.VendaMapper;
import com.perfumaria.model.BodySplashPreco;
import com.perfumaria.model.Cliente;
import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.DecantsPreco;
import com.perfumaria.model.ItensVenda;
import com.perfumaria.model.Produto;
import com.perfumaria.model.StatusVenda;
import com.perfumaria.model.TipoVenda;
import com.perfumaria.model.Venda;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.DecantsPrecoRepository;
import com.perfumaria.repository.ItensVendaRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class VendaService {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ItensVendaRepository itensVendaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private DecantsPrecoRepository decantsPrecoRepository;

    @Autowired
    private BodySplashPrecoRepository bodySplashPrecoRepository;

    @Transactional(readOnly = true)
    public Page<VendaResponseDTO> listar(int page, int size, TipoVenda tipoVenda,
                                         Boolean vendaFinalizada, Boolean vendaCancelada,
                                         CanalVendaOnline canalVendaOnline, String nomeCliente) {
        validarFiltros(page, size, vendaFinalizada, vendaCancelada);

        Specification<Venda> filtros = Specification.where(null);
        if (tipoVenda != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("tipoVenda"), tipoVenda));
        }
        if (Boolean.TRUE.equals(vendaFinalizada)) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), StatusVenda.FINALIZADA));
        }
        if (Boolean.TRUE.equals(vendaCancelada)) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), StatusVenda.CANCELADA));
        }
        if (canalVendaOnline != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("canalVendaOnline"), canalVendaOnline));
        }
        if (nomeCliente != null && !nomeCliente.isBlank()) {
            String termo = "%" + nomeCliente.trim().toLowerCase() + "%";
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.join("cliente").get("nome")), termo));
        }

        Page<Venda> vendas = vendaRepository.findAll(filtros,
            PageRequest.of(page, size, Sort.by("dataVenda").descending().and(Sort.by("idVenda").descending())));
        Map<Long, List<ItensVenda>> itensPorVenda = buscarItensDasVendas(vendas.getContent());
        return vendas.map(venda -> VendaMapper.toResponseComItens(venda,
            itensPorVenda.getOrDefault(venda.getIdVenda(), List.of())));
    }

    @Transactional(readOnly = true)
    public VendaResponseDTO buscarPorId(Long id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda nao encontrada"));
        List<ItensVenda> itens = itensVendaRepository.findByVenda(venda);
        return VendaMapper.toResponseComItens(venda, itens);
    }

    @Transactional
    public void criar(VendaRequestDTO request) {
        if (request.getItens() == null || request.getItens().isEmpty()) {
            throw new DadosInvalidosException("Lista de itens nao pode ser vazia");
        }

        double frete = normalizarFrete(request.getTipoVenda(), request.getFrete());

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));

        Venda venda = new Venda();
        venda.setCliente(cliente);
        venda.setDataVenda(LocalDate.now());
        venda.setDataEnvio(LocalDateTime.now());
        venda.setFormaPagamento(request.getForma());
        venda.setTipoVenda(request.getTipoVenda());
        venda.setCanalVendaOnline(normalizarCanal(request.getTipoVenda(), request.getCanalVendaOnline()));
        venda.setDesconto(request.getDesconto());
        venda.setValorFrete(frete);
        venda.setTipoDesconto(request.getTipoDesconto());
        venda.setStatus(StatusVenda.PENDENTE);

        double valorTotal = 0.0;
        for (ItemVendaRequestDTO itemReq : request.getItens()) {
            Produto produto = produtoRepository.findById(itemReq.getProdutoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto nao encontrado"));
            double precoTotal = produto.getPrecoVenda() * itemReq.getQuantidade();
            valorTotal += precoTotal;
        }

        venda.setValorTotal(valorTotal);
        venda.setSubtotal(valorTotal);
        Venda vendaSalva = vendaRepository.save(venda);

        for (ItemVendaRequestDTO itemReq : request.getItens()) {
            Produto produto = produtoRepository.findById(itemReq.getProdutoId()).orElseThrow();
            ItensVenda item = new ItensVenda();
            item.setVenda(vendaSalva);
            item.setCliente(cliente);
            item.setProduto(produto);
            item.setQuantidade(itemReq.getQuantidade());
            item.setPrecoTotal(produto.getPrecoVenda() * itemReq.getQuantidade());
            itensVendaRepository.save(item);
        }
    }

    @Transactional
    public VendaResponseDTO atualizar(Long id, VendaPatchRequestDTO request) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda nao encontrada"));

        if (request.getStatus() != null) {
            venda.setStatus(request.getStatus());
        }
        if (request.getTipoPagamento() != null) {
            venda.setFormaPagamento(request.getTipoPagamento());
        }
        if (request.getTipoVenda() != null) {
            venda.setTipoVenda(request.getTipoVenda());
        }
        if (request.getTipoDesconto() != null) {
            venda.setTipoDesconto(request.getTipoDesconto());
        }
        if (request.getTipoVenda() != null || request.getCanalVendaOnline() != null) {
            venda.setCanalVendaOnline(normalizarCanal(venda.getTipoVenda(), request.getCanalVendaOnline()));
        }

        Venda salva = vendaRepository.save(venda);
        List<ItensVenda> itens = itensVendaRepository.findByVenda(salva);
        return VendaMapper.toResponseComItens(salva, itens);
    }

    @Transactional
    public void remover(Long id) {
        if (!vendaRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Venda nao encontrada");
        }
        vendaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<VendaResponseDTO> buscarPorCliente(String nomeCliente) {
        List<Venda> vendas = vendaRepository.findByClienteNomeContainingIgnoreCase(nomeCliente);
        Map<Long, List<ItensVenda>> itensPorVenda = buscarItensDasVendas(vendas);
        return vendas.stream()
            .map(venda -> VendaMapper.toResponseComItens(venda,
                itensPorVenda.getOrDefault(venda.getIdVenda(), List.of())))
                .toList();
    }

        private Map<Long, List<ItensVenda>> buscarItensDasVendas(List<Venda> vendas) {
        if (vendas.isEmpty()) return Map.of();
        return itensVendaRepository.findByVendaIn(vendas).stream()
            .collect(Collectors.groupingBy(item -> item.getVenda().getIdVenda()));
        }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarItensParaVenda(String nome) {
        String termo = nome == null ? "" : nome.trim();
        List<ProdutoResponseDTO> produtos = produtoRepository.findByNomeContainingIgnoreCase(termo).stream()
                .map(VendaMapper::toProdutoResponse)
                .toList();

        List<ProdutoResponseDTO> decants = decantsPrecoRepository.findAll().stream()
                .filter(decant -> decant.getPerfume() != null)
                .filter(decant -> termo.isBlank() || decant.getPerfume().getNome().toLowerCase().contains(termo.toLowerCase()))
                .flatMap(this::extrairOpcoesDecant)
                .toList();

        List<ProdutoResponseDTO> bodySplash = bodySplashPrecoRepository.findAll().stream()
                .filter(produto -> produto.getProduto() != null)
                .filter(produto -> termo.isBlank() || produto.getProduto().getNome().toLowerCase().contains(termo.toLowerCase()))
                .flatMap(this::extrairOpcoesBodySplash)
                .toList();

        return Stream.concat(produtos.stream(), Stream.concat(decants.stream(), bodySplash.stream()))
                .sorted(Comparator.comparing(ProdutoResponseDTO::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private Stream<ProdutoResponseDTO> extrairOpcoesDecant(DecantsPreco decant) {
        Produto perfume = decant.getPerfume();
        if (perfume == null) {
            return Stream.empty();
        }

        return Stream.of(
                opcaoDecant(perfume, "2ml", decant.getPreco2ml(), 2),
                opcaoDecant(perfume, "3ml", decant.getPreco3ml(), 3),
                opcaoDecant(perfume, "5ml", decant.getPreco5ml(), 5),
                opcaoDecant(perfume, "10ml", decant.getPreco10ml(), 10)
        ).filter(java.util.Objects::nonNull);
    }

    private Stream<ProdutoResponseDTO> extrairOpcoesBodySplash(BodySplashPreco bodySplash) {
        Produto produto = bodySplash.getProduto();
        if (produto == null) {
            return Stream.empty();
        }

        return Stream.of(
                opcaoBodySplash(produto, "10ml", bodySplash.getPreco10ml(), 10),
                opcaoBodySplash(produto, "15ml", bodySplash.getPreco15ml(), 15),
                opcaoBodySplash(produto, "20ml", bodySplash.getPreco20ml(), 20),
                opcaoBodySplash(produto, "25ml", bodySplash.getPreco25ml(), 25),
                opcaoBodySplash(produto, "30ml", bodySplash.getPreco30ml(), 30)
        ).filter(java.util.Objects::nonNull);
    }

    private ProdutoResponseDTO opcaoDecant(Produto perfume, String volume, BigDecimal preco, int volumeMl) {
        if (preco == null) {
            return null;
        }
        ProdutoResponseDTO dto = new ProdutoResponseDTO();
        dto.setId(gerarIdComVolume(perfume.getIdProduto(), volumeMl));
        dto.setNome("Decant " + perfume.getNome() + " " + volume);
        dto.setPrecoVenda(preco.doubleValue());
        return dto;
    }

    private ProdutoResponseDTO opcaoBodySplash(Produto produto, String volume, BigDecimal preco, int volumeMl) {
        if (preco == null) {
            return null;
        }
        ProdutoResponseDTO dto = new ProdutoResponseDTO();
        dto.setId(gerarIdComVolume(produto.getIdProduto(), volumeMl));
        dto.setNome("Body Splash " + produto.getNome() + " " + volume);
        dto.setPrecoVenda(preco.doubleValue());
        return dto;
    }

    private Long gerarIdComVolume(Long produtoId, int volumeMl) {
        if (produtoId == null) {
            return (long) volumeMl;
        }
        return produtoId * 1000L + volumeMl;
    }

    private void validarFiltros(int page, int size, Boolean vendaFinalizada, Boolean vendaCancelada) {
        if (page < 0 || size < 1 || size > 100) {
            throw new DadosInvalidosException("Paginacao invalida: page deve ser maior ou igual a 0 e size entre 1 e 100");
        }
        if (Boolean.TRUE.equals(vendaFinalizada) && Boolean.TRUE.equals(vendaCancelada)) {
            throw new DadosInvalidosException("vendaFinalizada e vendaCancelada nao podem ser true ao mesmo tempo");
        }
    }

    private double normalizarFrete(TipoVenda tipoVenda, Double frete) {
        if (frete == null) return 0.0;
        if (!Double.isFinite(frete) || frete < 0) {
            throw new DadosInvalidosException("Frete deve ser um valor finito maior ou igual a zero");
        }
        if (tipoVenda == TipoVenda.PRESENCIAL && frete > 0) {
            throw new DadosInvalidosException("Venda presencial nao aceita frete");
        }
        return frete;
    }

    private CanalVendaOnline normalizarCanal(TipoVenda tipoVenda, CanalVendaOnline canalVendaOnline) {
        if (tipoVenda == null) {
            throw new DadosInvalidosException("Tipo de venda e obrigatorio");
        }
        if (tipoVenda == TipoVenda.ONLINE && canalVendaOnline == null) {
            throw new DadosInvalidosException("Canal da venda online e obrigatorio");
        }
        return tipoVenda == TipoVenda.PRESENCIAL ? null : canalVendaOnline;
    }
}
