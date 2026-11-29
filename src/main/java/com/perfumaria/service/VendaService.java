package com.perfumaria.service;

import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.venda.ItemVendaRequestDTO;
import com.perfumaria.dto.venda.VendaFiltroDTO;
import com.perfumaria.dto.venda.VendaPatchRequestDTO;
import com.perfumaria.dto.venda.VendaRequestDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
import com.perfumaria.dto.venda.VendaResumoDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.VendaMapper;
import com.perfumaria.model.BodySplashPreco;
import com.perfumaria.model.Cliente;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Medida;
import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.DecantsPreco;
import com.perfumaria.model.ItensVenda;
import com.perfumaria.model.Produto;
import com.perfumaria.model.StatusVenda;
import com.perfumaria.model.TipoItemVenda;
import com.perfumaria.model.TipoVenda;
import com.perfumaria.model.Venda;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.DecantsPrecoRepository;
import com.perfumaria.repository.ItensVendaRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.VendaRepository;
import com.perfumaria.repository.VendaResumoProjection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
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

    @Autowired
    private OrganizacaoAutenticadaService organizacaoService;

    @Transactional(readOnly = true)
    public Page<VendaResponseDTO> listar(int page, int size, TipoVenda tipoVenda,
                                         Boolean vendaFinalizada, Boolean vendaCancelada,
                                         CanalVendaOnline canalVendaOnline, String nomeCliente) {
        return listar(page, size, new VendaFiltroDTO(tipoVenda, vendaFinalizada, vendaCancelada,
                canalVendaOnline, nomeCliente, null, null, false));
    }

    @Transactional(readOnly = true)
    public Page<VendaResponseDTO> listar(int page, int size, VendaFiltroDTO filtro) {
        validarFiltros(page, size, filtro.vendaFinalizada(), filtro.vendaCancelada());

        Specification<Venda> filtros = Specification.where(null);
        Organizacao organizacao = organizacaoAtual();
        Long organizacaoId = organizacao == null ? null : organizacao.getIdOrganizacao();
        if (organizacaoId != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("organizacao").get("idOrganizacao"),
                    organizacaoId));
        }
        TipoVenda tipoVenda = filtro.tipoVenda();
        if (tipoVenda != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("tipoVenda"), tipoVenda));
        }
        if (Boolean.TRUE.equals(filtro.vendaFinalizada())) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), StatusVenda.FINALIZADA));
        }
        if (Boolean.TRUE.equals(filtro.vendaCancelada())) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), StatusVenda.CANCELADA));
        }
        if (filtro.excluirPendentes()) {
            filtros = filtros.and((root, query, cb) -> cb.notEqual(root.get("status"), StatusVenda.PENDENTE));
        }
        CanalVendaOnline canalVendaOnline = filtro.canalVendaOnline();
        if (canalVendaOnline != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("canalVendaOnline"), canalVendaOnline));
        }
        String nomeCliente = filtro.nomeCliente();
        if (nomeCliente != null && !nomeCliente.isBlank()) {
            String termo = "%" + nomeCliente.trim().toLowerCase() + "%";
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("cliente").get("nome")), termo));
        }
        String busca = filtro.busca();
        if (busca != null && !busca.isBlank()) {
            String termo = "%" + busca.trim().toLowerCase() + "%";
            Long idVenda = extrairIdVenda(busca);
            filtros = filtros.and((root, query, cb) -> {
                var porNome = cb.like(cb.lower(root.get("cliente").get("nome")), termo);
                return idVenda == null ? porNome : cb.or(porNome, cb.equal(root.get("idVenda"), idVenda));
            });
        }
        String formaPagamento = filtro.formaPagamento();
        if (formaPagamento != null && !formaPagamento.isBlank()) {
            List<String> valoresEquivalentes = formasPagamentoEquivalentes(organizacaoId, formaPagamento);
            filtros = filtros.and((root, query, cb) -> valoresEquivalentes.isEmpty()
                    ? cb.disjunction()
                    : root.get("formaPagamento").in(valoresEquivalentes));
        }

        Page<Venda> vendas = vendaRepository.findAll(filtros,
            PageRequest.of(page, size, Sort.by("dataHoraVenda").descending().and(Sort.by("idVenda").descending())));
        Map<Long, List<ItensVenda>> itensPorVenda = buscarItensDasVendas(vendas.getContent());
        return vendas.map(venda -> VendaMapper.toResponseComItens(venda,
            itensPorVenda.getOrDefault(venda.getIdVenda(), List.of())));
    }

    @Transactional(readOnly = true)
    public VendaResumoDTO resumo() {
        Organizacao organizacao = organizacaoAtual();
        VendaResumoProjection projecao = vendaRepository.buscarResumo(
                organizacao == null ? null : organizacao.getIdOrganizacao());
        int finalizadas = projecao == null || projecao.getFinalizadas() == null ? 0 : projecao.getFinalizadas().intValue();
        int canceladas = projecao == null || projecao.getCanceladas() == null ? 0 : projecao.getCanceladas().intValue();
        int pendentes = projecao == null || projecao.getPendentes() == null ? 0 : projecao.getPendentes().intValue();
        double faturamento = projecao == null || projecao.getFaturamento() == null ? 0.0 : projecao.getFaturamento();

        VendaResumoDTO dto = new VendaResumoDTO();
        dto.setVendasFinalizadas(finalizadas);
        dto.setVendasCanceladas(canceladas);
        dto.setVendasPendentes(pendentes);
        dto.setTotalVendas(finalizadas + canceladas + pendentes);
        dto.setFaturamentoTotal(BigDecimal.valueOf(faturamento).setScale(2, RoundingMode.HALF_UP).doubleValue());
        return dto;
    }

    private List<String> formasPagamentoEquivalentes(Long organizacaoId, String formaPagamento) {
        String codigo = normalizarFormaPagamento(formaPagamento);
        return vendaRepository.buscarFormasPagamentoDistintas(organizacaoId).stream()
                .filter(valor -> codigo.equals(normalizarFormaPagamento(valor)))
                .toList();
    }

    // Mesma normalizacao usada no frontend: "Cartao de Credito", "Cartão de crédito" e "CARTAO_CREDITO" sao equivalentes.
    static String normalizarFormaPagamento(String valor) {
        if (valor == null) return "";
        String semAcento = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "")
                .replace("_DE_", "_");
    }

    private static Long extrairIdVenda(String busca) {
        String valor = busca.trim().replaceFirst("(?i)^(v-?|#)", "");
        if (!valor.matches("\\d{1,18}")) return null;
        return Long.parseLong(valor);
    }

    @Transactional(readOnly = true)
    public VendaResponseDTO buscarPorId(Long id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda nao encontrada"));
        validarProprietario(venda);
        List<ItensVenda> itens = itensVendaRepository.findByVenda(venda);
        return VendaMapper.toResponseComItens(venda, itens);
    }

    @Transactional(readOnly = true)
    public VendaResponseDTO buscarPedidoOnline(Long id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido online nao encontrado"));
        validarProprietario(venda);
        if (venda.getTipoVenda() != TipoVenda.ONLINE) throw new RecursoNaoEncontradoException("Pedido online nao encontrado");
        return VendaMapper.toResponseComItens(venda, itensVendaRepository.findByVenda(venda));
    }

    @Transactional
    public VendaResponseDTO finalizarPedidoOnline(Long id, String codigoRastreio) {
        Venda venda = vendaRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido online nao encontrado"));
        validarProprietario(venda);
        if (venda.getTipoVenda() != TipoVenda.ONLINE) throw new RecursoNaoEncontradoException("Pedido online nao encontrado");
        if (venda.getStatus() == StatusVenda.CANCELADA) throw new DadosInvalidosException("Pedido cancelado nao pode ser finalizado nesta operacao");
        if (venda.getStatus() == StatusVenda.FINALIZADA) {
            return VendaMapper.toResponseComItens(venda, itensVendaRepository.findByVenda(venda));
        }
        VendaPatchRequestDTO request = new VendaPatchRequestDTO();
        request.setStatus(StatusVenda.FINALIZADA);
        request.setCodigoRastreio(codigoRastreio == null || codigoRastreio.isBlank() ? null : codigoRastreio.trim());
        return atualizar(id, request);
    }

    @Transactional
    public void criar(VendaRequestDTO request) {
        if (request.getItens() == null || request.getItens().isEmpty()) {
            throw new DadosInvalidosException("Lista de itens nao pode ser vazia");
        }

        double frete = normalizarFrete(request.getTipoVenda(), request.getFrete());

        Organizacao organizacao = organizacaoAtual();
        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));
        if (!OrganizacaoAutenticadaService.pertence(cliente.getOrganizacao(), organizacao)) {
            throw new RecursoNaoEncontradoException("Cliente nao encontrado");
        }

        Venda venda = new Venda();
        venda.setCliente(cliente);
        venda.setOrganizacao(organizacao);
        LocalDateTime agoraLocal = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"));
        venda.setDataHoraVenda(agoraLocal);
        venda.setFormaPagamento(request.getForma());
        venda.setTipoVenda(request.getTipoVenda());
        venda.setCanalVendaOnline(normalizarCanal(request.getTipoVenda(), request.getCanalVendaOnline()));
        venda.setDesconto(request.getDesconto());
        venda.setValorFrete(frete);
        venda.setTipoDesconto(request.getTipoDesconto());
        venda.setStatus(request.getTipoVenda() == TipoVenda.PRESENCIAL
            ? StatusVenda.FINALIZADA : StatusVenda.PENDENTE);

        List<ItemVendaResolvido> itensResolvidos = request.getItens().stream()
                .map(item -> resolverItemVenda(item, organizacao))
                .toList();
        Map<Long, Integer> quantidadesPorProduto = new TreeMap<>();
        for (ItemVendaResolvido item : itensResolvidos) {
            if (item.getTipoItem() == TipoItemVenda.PRODUTO) {
                somarQuantidadeEstoque(quantidadesPorProduto, item.getProdutoBase().getIdProduto(), item.getQuantidade());
            }
        }
        for (ItemVendaResolvido item : itensResolvidos) {
            if (item.getTipoItem() == TipoItemVenda.PRODUTO) {
                validarEstoqueProduto(item.getProdutoBase(), quantidadesPorProduto.get(item.getProdutoBase().getIdProduto()));
            }
        }

        double subtotal = itensResolvidos.stream()
                .mapToDouble(ItemVendaResolvido::getPrecoTotal)
                .sum();
        validarSubtotal(subtotal);

        double desconto = normalizarDesconto(request.getDesconto(), request.getTipoDesconto(), subtotal);
        venda.setDesconto(request.getDesconto() == null ? 0.0 : request.getDesconto());
        venda.setSubtotal(subtotal);
        validarValorFinal(subtotal, desconto, frete);
        venda.setValorTotal(subtotal);
        reservarEstoque(quantidadesPorProduto);
        venda.setEstoqueReservado(!quantidadesPorProduto.isEmpty());
        Venda vendaSalva = vendaRepository.save(venda);

        for (ItemVendaResolvido itemResolvido : itensResolvidos) {
            ItensVenda item = new ItensVenda();
            item.setVenda(vendaSalva);
            item.setCliente(cliente);
            item.setProduto(itemResolvido.getProdutoBase());
            item.setQuantidade(itemResolvido.getQuantidade());
            item.setPrecoTotal(itemResolvido.getPrecoTotal());
            item.setCustoTotalSnapshot(itemResolvido.getCustoTotalSnapshot());
            item.setTipoItem(itemResolvido.getTipoItem());
            item.setVolumeMl(itemResolvido.getVolumeMl());
            item.setValorUnitario(itemResolvido.getPrecoUnitario());
            item.setNomeItem(itemResolvido.getNomeItem());
            itensVendaRepository.save(item);
        }
    }

    @Transactional
    public VendaResponseDTO atualizar(Long id, VendaPatchRequestDTO request) {
        Venda venda = vendaRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda nao encontrada"));
        validarProprietario(venda);

        StatusVenda statusAnterior = venda.getStatus();
        StatusVenda statusResultante = request.getStatus() == null ? venda.getStatus() : request.getStatus();
        TipoVenda tipoResultante = request.getTipoVenda() == null ? venda.getTipoVenda() : request.getTipoVenda();
        if (tipoResultante == TipoVenda.PRESENCIAL && statusResultante == StatusVenda.PENDENTE) {
            throw new DadosInvalidosException("Vendas presenciais nao podem ficar pendentes");
        }
        CanalVendaOnline canalResultante = venda.getCanalVendaOnline();
        if (request.getTipoVenda() != null || request.getCanalVendaOnline() != null) {
            canalResultante = normalizarCanal(tipoResultante, request.getCanalVendaOnline() == null
                    ? canalResultante : request.getCanalVendaOnline());
        }
        String codigoResultante = venda.getCodigoRastreio();
        if (request.getCodigoRastreio() != null) {
            codigoResultante = request.getCodigoRastreio().trim();
            if (codigoResultante.isEmpty()) {
                throw new DadosInvalidosException("Codigo de rastreio nao pode ser vazio");
            }
        }
        if (codigoResultante != null && (statusResultante != StatusVenda.FINALIZADA
                || tipoResultante != TipoVenda.ONLINE || canalResultante != CanalVendaOnline.WHATSAPP)) {
            throw new DadosInvalidosException(
                    "Codigo de rastreio so pode existir em venda finalizada, online via WhatsApp");
        }

        if (request.getTipoPagamento() != null) {
            venda.setFormaPagamento(request.getTipoPagamento());
        }
        venda.setTipoVenda(tipoResultante);
        if (request.getTipoDesconto() != null) {
            venda.setTipoDesconto(request.getTipoDesconto());
        }
        venda.setCanalVendaOnline(canalResultante);
        venda.setCodigoRastreio(codigoResultante);
        venda.setStatus(statusResultante);

        List<ItensVenda> itensDaVenda = itensVendaRepository.findByVenda(venda);
        double subtotal = calcularSubtotal(itensDaVenda);
        Double descontoInformado = request.getDesconto();
        double descontoRaw = descontoInformado == null
                ? (venda.getDesconto() == null ? 0.0 : venda.getDesconto())
                : descontoInformado;
        double descontoAplicado = normalizarDesconto(
                descontoRaw, venda.getTipoDesconto(), subtotal);
        double frete = normalizarFrete(venda.getTipoVenda(), venda.getValorFrete());
        venda.setSubtotal(subtotal);
        venda.setDesconto(descontoRaw);
        venda.setValorFrete(frete);
        validarValorFinal(subtotal, descontoAplicado, frete);
        venda.setValorTotal(subtotal);

        if (statusResultante == StatusVenda.CANCELADA && venda.isEstoqueReservado()) {
            devolverEstoque(quantidadesEstoque(itensDaVenda));
            venda.setEstoqueReservado(false);
        } else if (statusAnterior == StatusVenda.CANCELADA && statusResultante != StatusVenda.CANCELADA) {
            Map<Long, Integer> quantidades = quantidadesEstoque(itensDaVenda);
            reservarEstoque(quantidades);
            venda.setEstoqueReservado(!quantidades.isEmpty());
        }

        Venda salva = vendaRepository.save(venda);
        return VendaMapper.toResponseComItens(salva, itensDaVenda);
    }

    @Transactional
    public void removerCodigoRastreio(Long id) {
        Venda venda = vendaRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda nao encontrada"));
        validarProprietario(venda);
        venda.setCodigoRastreio(null);
        vendaRepository.save(venda);
    }

    @Transactional
    public void remover(Long id) {
        Venda venda = vendaRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda nao encontrada"));
        validarProprietario(venda);
        if (venda.isEstoqueReservado()) {
            devolverEstoque(quantidadesEstoque(itensVendaRepository.findByVenda(venda)));
        }
        vendaRepository.delete(venda);
    }

    @Transactional(readOnly = true)
    public List<VendaResponseDTO> buscarPorCliente(String nomeCliente) {
        Organizacao org = organizacaoAtual();
        List<Venda> vendas = org == null ? vendaRepository.findByClienteNomeContainingIgnoreCase(nomeCliente)
                : vendaRepository.findByClienteNomeContainingIgnoreCaseAndOrganizacao_IdOrganizacao(
                    nomeCliente, org.getIdOrganizacao());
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
        Organizacao organizacao = organizacaoAtual();
        Long organizacaoId = organizacao == null ? null : organizacao.getIdOrganizacao();
        List<ProdutoResponseDTO> produtos = produtoRepository.buscarAtivosParaVenda(organizacaoId, termo).stream()
                .map(VendaMapper::toProdutoResponse)
                .toList();

        List<ProdutoResponseDTO> decants = decantsPrecoRepository.buscarAtivosParaVenda(organizacaoId, termo).stream()
                .flatMap(this::extrairOpcoesDecant)
                .toList();

        List<ProdutoResponseDTO> bodySplash = bodySplashPrecoRepository.buscarAtivosParaVenda(organizacaoId, termo).stream()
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
        dto.setProdutoBaseId(perfume.getIdProduto());
        dto.setVolumeMl(volumeMl);
        dto.setTipoProduto("PERFUME");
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
        dto.setProdutoBaseId(produto.getIdProduto());
        dto.setVolumeMl(volumeMl);
        dto.setTipoProduto("BODY_SPLASH");
        return dto;
    }

    private Long gerarIdComVolume(Long produtoId, int volumeMl) {
        if (produtoId == null) {
            return (long) volumeMl;
        }
        return produtoId * 1000L + volumeMl;
    }

    private ItemVendaResolvido resolverItemVenda(ItemVendaRequestDTO itemReq, Organizacao organizacao) {
        if (itemReq == null || itemReq.getProdutoId() == null) {
            throw new DadosInvalidosException("Produto informado e obrigatorio");
        }
        if (itemReq.getQuantidade() == null || itemReq.getQuantidade() < 1) {
            throw new DadosInvalidosException("Quantidade invalida para o item");
        }

        Produto produtoBase = produtoRepository.findById(itemReq.getProdutoId()).orElse(null);
        if (itemReq.getVolumeMl() == null && produtoBase != null) {
            validarOrganizacaoProduto(produtoBase, organizacao);
            validarProdutoAtivo(produtoBase);
            validarEstoqueProduto(produtoBase, itemReq.getQuantidade());
            validarPrecoUnitario(produtoBase.getPrecoVenda());
            return new ItemVendaResolvido(produtoBase, TipoItemVenda.PRODUTO, null, produtoBase.getPrecoVenda(),
                    calcularCustoTotal(produtoBase, null, itemReq.getQuantidade()), produtoBase.getNome(), itemReq.getQuantidade());
        }

        long produtoBaseId = itemReq.getVolumeMl() != null ? itemReq.getProdutoId() : itemReq.getProdutoId() / 1000L;
        int volumeMl = itemReq.getVolumeMl() != null ? itemReq.getVolumeMl() : (int) (itemReq.getProdutoId() % 1000L);

        if (produtoBaseId <= 0 || volumeMl <= 0) {
            throw new RecursoNaoEncontradoException("Produto nao encontrado");
        }

        Produto produtoReferencia = produtoRepository.findById(produtoBaseId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto-base nao encontrado"));

        validarOrganizacaoProduto(produtoReferencia, organizacao);
        validarProdutoAtivo(produtoReferencia);

        if (produtoReferencia.getTipoProduto() == null || produtoReferencia.getTipoProduto().getCodigo() == null) {
            throw new DadosInvalidosException("Produto sem tipo nao pode ser vendido como apresentacao fracionada");
        }

        String tipoProduto = produtoReferencia.getTipoProduto().getCodigo();
        if ("PERFUME".equalsIgnoreCase(tipoProduto)) {
            DecantsPreco decant = decantsPrecoRepository.findByPerfume_IdProduto(produtoBaseId, PageRequest.of(0, 20))
                    .stream()
                    .findFirst()
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Preco de decant nao encontrado para o perfume informado"));

            BigDecimal precoUnitario = resolverPrecoDecant(decant, volumeMl);
            if (!Integer.valueOf(1).equals(decant.getStatus())) {
                throw new DadosInvalidosException("Preco de decant inativo nao pode ser vendido");
            }
            if (precoUnitario == null) {
                throw new DadosInvalidosException("Volume de decant nao suportado: " + volumeMl + "ml");
            }
            validarPrecoUnitario(precoUnitario.doubleValue());

            return new ItemVendaResolvido(produtoReferencia, TipoItemVenda.DECANT, volumeMl, precoUnitario.doubleValue(),
                    calcularCustoTotal(produtoReferencia, volumeMl, itemReq.getQuantidade()),
                    "Decant " + produtoReferencia.getNome() + " " + volumeMl + "ml", itemReq.getQuantidade());
        }

        if ("BODY_SPLASH".equalsIgnoreCase(tipoProduto)) {
            BodySplashPreco bodySplash = bodySplashPrecoRepository.findByProduto_IdProduto(produtoBaseId, PageRequest.of(0, 20))
                    .stream()
                    .findFirst()
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Preco de body splash nao encontrado para o produto informado"));

            BigDecimal precoUnitario = resolverPrecoBodySplash(bodySplash, volumeMl);
            if (!Integer.valueOf(1).equals(bodySplash.getStatus())) {
                throw new DadosInvalidosException("Preco de body splash inativo nao pode ser vendido");
            }
            if (precoUnitario == null) {
                throw new DadosInvalidosException("Volume de body splash nao suportado: " + volumeMl + "ml");
            }
            validarPrecoUnitario(precoUnitario.doubleValue());

            return new ItemVendaResolvido(produtoReferencia, TipoItemVenda.BODY_SPLASH_FRACIONADO, volumeMl,
                    precoUnitario.doubleValue(), calcularCustoTotal(produtoReferencia, volumeMl, itemReq.getQuantidade()),
                    "Body Splash " + produtoReferencia.getNome() + " " + volumeMl + "ml", itemReq.getQuantidade());
        }

        throw new DadosInvalidosException("ID de produto virtual invalido para a categoria atual");
    }

    private void validarProdutoAtivo(Produto produto) {
        if (!Integer.valueOf(1).equals(produto.getStatus())) {
            throw new DadosInvalidosException("Produto inativo nao pode ser vendido");
        }
    }

    private BigDecimal resolverPrecoDecant(DecantsPreco decant, int volumeMl) {
        if (decant == null) {
            return null;
        }
        return switch (volumeMl) {
            case 2 -> decant.getPreco2ml();
            case 3 -> decant.getPreco3ml();
            case 5 -> decant.getPreco5ml();
            case 10 -> decant.getPreco10ml();
            default -> null;
        };
    }

    private BigDecimal resolverPrecoBodySplash(BodySplashPreco bodySplash, int volumeMl) {
        if (bodySplash == null) {
            return null;
        }
        return switch (volumeMl) {
            case 10 -> bodySplash.getPreco10ml();
            case 15 -> bodySplash.getPreco15ml();
            case 20 -> bodySplash.getPreco20ml();
            case 25 -> bodySplash.getPreco25ml();
            case 30 -> bodySplash.getPreco30ml();
            default -> null;
        };
    }

    private Map<Long, Integer> agregarQuantidadesPorProduto(List<ItemVendaRequestDTO> itens) {
        Map<Long, Integer> totais = new HashMap<>();
        for (ItemVendaRequestDTO item : itens) {
            if (item == null || item.getProdutoId() == null) {
                continue;
            }
            long produtoBaseId = detectarProdutoBaseId(item.getProdutoId());
            if (produtoBaseId <= 0) {
                continue;
            }
            totais.merge(produtoBaseId, item.getQuantidade() == null ? 0 : item.getQuantidade(), Integer::sum);
        }
        return totais;
    }

    private long detectarProdutoBaseId(Long produtoId) {
        if (produtoId == null) {
            return 0L;
        }
        if (produtoRepository.existsById(produtoId)) {
            return produtoId;
        }
        long produtoBaseId = produtoId / 1000L;
        int volumeMl = (int) (produtoId % 1000L);
        if (produtoBaseId <= 0 || volumeMl <= 0) {
            return 0L;
        }
        return produtoBaseId;
    }

    private void somarQuantidadeEstoque(Map<Long, Integer> quantidades, Long produtoId, Integer quantidade) {
        try {
            quantidades.merge(produtoId, quantidade, Math::addExact);
        } catch (ArithmeticException exception) {
            throw new DadosInvalidosException("Quantidade total de produto excede o limite permitido");
        }
    }

    private Map<Long, Integer> quantidadesEstoque(List<ItensVenda> itens) {
        Map<Long, Integer> quantidades = new TreeMap<>();
        for (ItensVenda item : itens) {
            if (item.getTipoItem() == TipoItemVenda.PRODUTO) {
                somarQuantidadeEstoque(quantidades, item.getProduto().getIdProduto(), item.getQuantidade());
            }
        }
        return quantidades;
    }

    private void reservarEstoque(Map<Long, Integer> quantidades) {
        for (Map.Entry<Long, Integer> entrada : quantidades.entrySet()) {
            if (produtoRepository.reservarEstoque(entrada.getKey(), entrada.getValue()) != 1) {
                throw new DadosInvalidosException("Estoque insuficiente para o produto " + entrada.getKey());
            }
        }
    }

    private void devolverEstoque(Map<Long, Integer> quantidades) {
        for (Map.Entry<Long, Integer> entrada : quantidades.entrySet()) {
            if (produtoRepository.devolverEstoque(entrada.getKey(), entrada.getValue()) != 1) {
                throw new RecursoNaoEncontradoException("Produto da reserva nao encontrado");
            }
        }
    }

    private void validarEstoqueProduto(Produto produto, Integer quantidade) {
        if (produto == null) {
            return;
        }
        if (produto.getEstoqueAtual() == null) {
            return;
        }
        if (quantidade > produto.getEstoqueAtual()) {
            throw new DadosInvalidosException("Estoque insuficiente para o produto " + produto.getNome());
        }
    }

    private static class ItemVendaResolvido {
        private final Produto produtoBase;
        private final TipoItemVenda tipoItem;
        private final Integer volumeMl;
        private final Double precoUnitario;
        private final Double custoTotalSnapshot;
        private final String nomeItem;
        private final Integer quantidade;

        private ItemVendaResolvido(Produto produtoBase, TipoItemVenda tipoItem, Integer volumeMl, Double precoUnitario,
                                   Double custoTotalSnapshot, String nomeItem, Integer quantidade) {
            this.produtoBase = produtoBase;
            this.tipoItem = tipoItem;
            this.volumeMl = volumeMl;
            this.precoUnitario = precoUnitario;
            this.custoTotalSnapshot = custoTotalSnapshot;
            this.nomeItem = nomeItem;
            this.quantidade = quantidade;
        }

        public Produto getProdutoBase() {
            return produtoBase;
        }

        public TipoItemVenda getTipoItem() {
            return tipoItem;
        }

        public Integer getVolumeMl() {
            return volumeMl;
        }

        public Double getPrecoUnitario() {
            return precoUnitario;
        }

        public String getNomeItem() {
            return nomeItem;
        }

        public Integer getQuantidade() {
            return quantidade;
        }

        public Double getPrecoTotal() {
            return precoUnitario * quantidade;
        }

        public Double getCustoTotalSnapshot() { return custoTotalSnapshot; }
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

    private double normalizarDesconto(Double descontoRequisitado, com.perfumaria.model.TipoDesconto tipo, double subtotal) {
        double valor = descontoRequisitado == null ? 0.0 : descontoRequisitado;
        if (!Double.isFinite(valor) || valor < 0) {
            throw new DadosInvalidosException("Desconto deve ser um valor finito maior ou igual a zero");
        }
        if (valor == 0) return 0;
        if (tipo == null) throw new DadosInvalidosException("Tipo de desconto e obrigatorio quando houver desconto");
        if (tipo == com.perfumaria.model.TipoDesconto.PERCENTUAL) {
            if (valor > 100) throw new DadosInvalidosException("Desconto percentual deve estar entre 0 e 100");
            return subtotal * valor / 100.0;
        }
        if (valor > subtotal) throw new DadosInvalidosException("Desconto nao pode exceder o subtotal");
        return valor;
    }

    private void validarValorFinal(double subtotal, double desconto, double frete) {
        validarSubtotal(subtotal);
        double total = subtotal - desconto + frete;
        if (!Double.isFinite(total) || total < 0) {
            throw new DadosInvalidosException("Valor total da venda invalido");
        }
    }

    private double calcularSubtotal(List<ItensVenda> itens) {
        double subtotal = 0.0;
        for (ItensVenda item : itens) {
            if (item.getPrecoTotal() == null || !Double.isFinite(item.getPrecoTotal())
                    || item.getPrecoTotal() < 0) {
                throw new DadosInvalidosException("Item da venda possui valor total invalido");
            }
            subtotal += item.getPrecoTotal();
        }
        validarSubtotal(subtotal);
        return subtotal;
    }

    private void validarSubtotal(double subtotal) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new DadosInvalidosException("Subtotal da venda invalido");
        }
    }

    private void validarPrecoUnitario(Double preco) {
        if (preco == null || !Double.isFinite(preco) || preco < 0) {
            throw new DadosInvalidosException("Preco unitario deve ser finito e maior ou igual a zero");
        }
    }

    private double calcularCustoTotal(Produto produto, Integer volumeMl, int quantidade) {
        Double custo = produto.getPrecoPago();
        if (custo == null || !Double.isFinite(custo) || custo < 0) {
            throw new DadosInvalidosException("Produto sem custo de compra valido para registrar o historico");
        }
        if (volumeMl == null) return custo * quantidade;
        Double volumeProduto = produto.getVolume();
        if (volumeProduto == null || !Double.isFinite(volumeProduto) || volumeProduto <= 0) {
            throw new DadosInvalidosException("Produto fracionado sem volume base valido");
        }
        double volumeBaseMl = switch (produto.getMedida() == null ? Medida.UNIDADE : produto.getMedida()) {
            case ML -> volumeProduto;
            case L -> volumeProduto * 1000.0;
            default -> throw new DadosInvalidosException("Unidade do produto nao permite venda fracionada em ml");
        };
        if (volumeMl > volumeBaseMl) {
            throw new DadosInvalidosException("Volume fracionado excede o volume do produto");
        }
        return custo * (volumeMl / volumeBaseMl) * quantidade;
    }

    private Organizacao organizacaoAtual() {
        return organizacaoService == null ? null : organizacaoService.obter();
    }

    private boolean pertenceAOrganizacao(Produto produto, Organizacao org) {
        return OrganizacaoAutenticadaService.pertence(produto.getOrganizacao(), org);
    }

    private void validarOrganizacaoProduto(Produto produto, Organizacao org) {
        if (!pertenceAOrganizacao(produto, org)) {
            throw new RecursoNaoEncontradoException("Produto nao encontrado");
        }
    }

    private void validarProprietario(Venda venda) {
        if (!OrganizacaoAutenticadaService.pertence(venda.getOrganizacao(), organizacaoAtual())) {
            throw new RecursoNaoEncontradoException("Venda nao encontrada");
        }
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
