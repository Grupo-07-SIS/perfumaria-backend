package com.perfumaria.service;

import com.perfumaria.dto.dashboard.*;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.mapper.VendaMapper;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.TipoItemVenda;
import com.perfumaria.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class DashboardService {
    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final OrganizacaoAutenticadaService organizacaoService;

    public DashboardService(VendaRepository vendaRepository, ProdutoRepository produtoRepository,
                            OrganizacaoAutenticadaService organizacaoService) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.organizacaoService = organizacaoService;
    }

    @Transactional(readOnly = true)
    public DashboardKpisDTO buscarKpis(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        Organizacao organizacao = organizacaoService.obter();
        Long orgId = organizacao.getIdOrganizacao();
        VendaTotaisProjection totais = vendaRepository.buscarTotaisDashboard(orgId, inicioDoPeriodo(inicio), fimExclusivo(fim));
        double custo = obterCustoHistorico(orgId, inicio, fim);
        double margem = calcularMargemPercentual(totais.getFaturamentoTotal(), custo);
        VendaTotaisProjection anteriores = null;
        double margemAnterior = 0;
        if (inicio != null && fim != null) {
            long dias = ChronoUnit.DAYS.between(inicio, fim) + 1;
            LocalDate fimAnterior = inicio.minusDays(1);
            LocalDate inicioAnterior = fimAnterior.minusDays(dias - 1);
            anteriores = vendaRepository.buscarTotaisDashboard(orgId, inicioDoPeriodo(inicioAnterior), fimExclusivo(fimAnterior));
            margemAnterior = calcularMargemPercentual(anteriores.getFaturamentoTotal(),
                    obterCustoHistorico(orgId, inicioAnterior, fimAnterior));
        }
        long limite = organizacao.getLimite() == null ? 0 : organizacao.getLimite();
        return new DashboardKpisDTO(
                new DashboardKpisDTO.VendasPeriodoDTO(totais.getTotalVendas(),
                        anteriores == null ? 0 : calcularVariacaoPercentual(totais.getTotalVendas(), anteriores.getTotalVendas())),
                new DashboardKpisDTO.IndicadorComparativoDTO(totais.getFaturamentoTotal(),
                        anteriores == null ? 0 : calcularVariacaoPercentual(totais.getFaturamentoTotal(), anteriores.getFaturamentoTotal())),
                new DashboardKpisDTO.IndicadorComparativoDTO(margem,
                        anteriores == null ? 0 : calcularVariacaoPercentual(margem, margemAnterior)),
                produtoRepository.countByOrganizacao_IdOrganizacaoAndStatusAndEstoqueAtualLessThanEqual(
                    orgId, 1, (int) limite));
    }

    @Transactional(readOnly = true)
    public VendasPorCanalResponse buscarVendasPorCanal(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        Long organizacaoId = organizacaoService.obter().getIdOrganizacao();
        return vendaRepository.buscarVendasPorCanal(organizacaoId, inicioDoPeriodo(inicio), fimExclusivo(fim));
    }

    @Transactional(readOnly = true)
    public EstoqueCriticoResponse buscarEstoqueCritico() {
        Organizacao org = organizacaoService.obter();
        int limite = org.getLimite() == null ? 0 : org.getLimite();
        return new EstoqueCriticoResponse(produtoRepository.buscarMaisCriticos(org.getIdOrganizacao(), limite, PageRequest.of(0, 4))
                .stream().map(p -> new ProdutoCriticoResponse(p.getIdProduto(), p.getNome(), p.getEstoqueAtual())).toList());
    }

    @Transactional(readOnly = true)
    public VendasRecentesResponse buscarVendasRecentes() {
        Long orgId = organizacaoService.obter().getIdOrganizacao();
        List<VendaRecenteResponse> vendas = vendaRepository
                .findAllByOrganizacao_IdOrganizacaoOrderByDataHoraVendaDescIdVendaDesc(orgId, PageRequest.of(0, 6))
                .stream().map(v -> new VendaRecenteResponse(v.getIdVenda(), v.getCliente().getNome(),
                    BigDecimal.valueOf(VendaMapper.calcularValorFinal(v)), v.getDataHoraVenda().toString(),
                        v.getFormaPagamento(), v.getStatus())).toList();
        return new VendasRecentesResponse(vendas);
    }

    @Transactional(readOnly = true)
    public DistribuicaoCategoriasResponse buscarDistribuicaoCategorias(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        List<CategoriaDistribuicaoResponse> categorias = vendaRepository
                .buscarDistribuicaoCategorias(organizacaoService.obter().getIdOrganizacao(), inicioDoPeriodo(inicio), fimExclusivo(fim))
                .stream().map(c -> new CategoriaDistribuicaoResponse(c.getCategoriaId(), c.getCategoria(),
                        BigDecimal.valueOf(c.getValor()))).toList();
        BigDecimal total = categorias.stream().map(CategoriaDistribuicaoResponse::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DistribuicaoCategoriasResponse(categorias, total);
    }

    @Transactional(readOnly = true)
    public DistribuicaoTiposProdutoResponse buscarDistribuicaoTiposProduto(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        Map<String, Double> valores = new LinkedHashMap<>();
        TIPOS_DISTRIBUICAO.keySet().forEach(tipo -> valores.put(tipo, 0.0));
        vendaRepository.buscarDistribuicaoTiposProduto(organizacaoService.obter().getIdOrganizacao(),
                        inicioDoPeriodo(inicio), fimExclusivo(fim))
                .forEach(linha -> valores.merge(classificarTipoVendido(linha.getTipoItem(), linha.getTipoProduto()),
                        linha.getValor() == null ? 0.0 : linha.getValor(), Double::sum));
        List<TipoProdutoDistribuicaoResponse> tipos = valores.entrySet().stream()
                .filter(valor -> valor.getValue() > 0)
                .map(valor -> new TipoProdutoDistribuicaoResponse(valor.getKey(), TIPOS_DISTRIBUICAO.get(valor.getKey()),
                        BigDecimal.valueOf(valor.getValue())))
                .toList();
        BigDecimal total = tipos.stream().map(TipoProdutoDistribuicaoResponse::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DistribuicaoTiposProdutoResponse(tipos, total);
    }

    private static final Map<String, String> TIPOS_DISTRIBUICAO;

    static {
        Map<String, String> tipos = new LinkedHashMap<>();
        tipos.put("PERFUME", "Perfumes");
        tipos.put("BODY_SPLASH", "Body Splash");
        tipos.put("DECANT", "Decants");
        TIPOS_DISTRIBUICAO = Collections.unmodifiableMap(tipos);
    }

    // Decant e body splash fracionado sao definidos pelo item vendido; vendas inteiras usam o tipo do produto.
    // O dashboard exibe apenas tres tipos: o que nao for perfume nem body splash entra em Decants.
    private static String classificarTipoVendido(TipoItemVenda tipoItem, String tipoProduto) {
        if (tipoItem == TipoItemVenda.DECANT) return "DECANT";
        if (tipoItem == TipoItemVenda.BODY_SPLASH_FRACIONADO) return "BODY_SPLASH";
        if ("BODY_SPLASH".equalsIgnoreCase(tipoProduto)) return "BODY_SPLASH";
        if ("PERFUME".equalsIgnoreCase(tipoProduto)) return "PERFUME";
        return "DECANT";
    }

    @Transactional(readOnly = true)
    public TopProdutosResponse buscarTopProdutos(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        AtomicInteger pos = new AtomicInteger(1);
        List<TopProdutoResponse> produtos = vendaRepository
                .buscarTopProdutos(organizacaoService.obter().getIdOrganizacao(), inicioDoPeriodo(inicio), fimExclusivo(fim), PageRequest.of(0, 5))
                .stream().map(p -> new TopProdutoResponse(pos.getAndIncrement(), p.getProdutoId(), p.getNomeProduto(),
                        p.getCategoria(), p.getQuantidadeVendas())).toList();
        return new TopProdutosResponse(produtos);
    }

    @Transactional(readOnly = true)
    public SerieTemporalResponseDTO buscarSerieTemporal(LocalDate inicio, LocalDate fim, AgrupamentoTemporal agrupamento) {
        if (inicio == null || fim == null) throw new DadosInvalidosException("dataInicio e dataFim sao obrigatorios");
        validarPeriodo(inicio, fim);
        if (agrupamento == null) throw new DadosInvalidosException("agrupamento deve ser HORA, DIA ou MES");
        Long orgId = organizacaoService.obter().getIdOrganizacao();
        List<SerieTemporalProjection> rows = switch (agrupamento) {
            case HORA -> vendaRepository.buscarSeriePorHora(orgId, inicioDoPeriodo(inicio), fimExclusivo(fim));
            case DIA -> vendaRepository.buscarSeriePorDia(orgId, inicioDoPeriodo(inicio), fimExclusivo(fim));
            case MES -> vendaRepository.buscarSeriePorMes(orgId, inicioDoPeriodo(inicio), fimExclusivo(fim));
        };
        Map<LocalDateTime, SerieTemporalProjection> indexed = new HashMap<>();
        for (SerieTemporalProjection r : rows) {
            LocalDateTime key = switch (agrupamento) {
                case HORA -> LocalDateTime.of(r.getAno(), r.getMes(), r.getDia(), r.getHora(), 0);
                case DIA -> LocalDate.of(r.getAno(), r.getMes(), r.getDia()).atStartOfDay();
                case MES -> LocalDate.of(r.getAno(), r.getMes(), 1).atStartOfDay();
            };
            indexed.put(key, r);
        }
        List<SerieTemporalPontoDTO> points = new ArrayList<>();
        LocalDateTime cursor = switch (agrupamento) {
            case HORA, DIA -> inicio.atStartOfDay();
            case MES -> YearMonth.from(inicio).atDay(1).atStartOfDay();
        };
        LocalDateTime last = switch (agrupamento) {
            case HORA -> fim.atTime(23, 0);
            case DIA -> fim.atStartOfDay();
            case MES -> YearMonth.from(fim).atDay(1).atStartOfDay();
        };
        while (!cursor.isAfter(last)) {
            SerieTemporalProjection r = indexed.get(cursor);
            String label = switch (agrupamento) {
                case HORA -> cursor.format(DateTimeFormatter.ofPattern("HH")) + "h";
                case DIA -> cursor.format(DateTimeFormatter.ofPattern("dd/MM"));
                case MES -> cursor.format(DateTimeFormatter.ofPattern("MM/yyyy"));
            };
            points.add(new SerieTemporalPontoDTO(cursor, label, r == null ? 0 : r.getVendas(),
                    BigDecimal.valueOf(r == null || r.getFaturamento() == null ? 0.0 : r.getFaturamento())));
            cursor = switch (agrupamento) {
                case HORA -> cursor.plusHours(1);
                case DIA -> cursor.plusDays(1);
                case MES -> cursor.plusMonths(1);
            };
        }
        return new SerieTemporalResponseDTO(points);
    }

    private double calcularMargemPercentual(double receita, double custo) {
        return receita == 0.0 ? 0.0 : ((receita - custo) / receita) * 100.0;
    }

    private double obterCustoHistorico(Long organizacaoId, LocalDate inicio, LocalDate fim) {
        if (vendaRepository.contarItensSemCustoSnapshot(organizacaoId, inicioDoPeriodo(inicio), fimExclusivo(fim)) > 0) {
            throw new DadosInvalidosException(
                    "Existem itens historicos sem custo snapshot; execute a migracao manual de custos antes de consultar a margem");
        }
        return vendaRepository.buscarCustoVendasFinalizadas(organizacaoId, inicioDoPeriodo(inicio), fimExclusivo(fim));
    }

    private LocalDateTime inicioDoPeriodo(LocalDate inicio) {
        return inicio == null ? null : inicio.atStartOfDay();
    }

    private LocalDateTime fimExclusivo(LocalDate fim) {
        return fim == null ? null : fim.plusDays(1).atStartOfDay();
    }

    private double calcularVariacaoPercentual(double atual, double anterior) {
        if (anterior == 0.0) return atual == 0.0 ? 0.0 : 100.0;
        return ((atual - anterior) / Math.abs(anterior)) * 100.0;
    }

    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim))
            throw new DadosInvalidosException("dataInicio deve ser anterior ou igual a dataFim");
    }
}
