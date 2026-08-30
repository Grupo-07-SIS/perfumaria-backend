package com.perfumaria.service;

import com.perfumaria.dto.dashboard.DashboardKpisDTO;
import com.perfumaria.dto.dashboard.EstoqueCriticoResponse;
import com.perfumaria.dto.dashboard.ProdutoCriticoResponse;
import com.perfumaria.dto.dashboard.CategoriaDistribuicaoResponse;
import com.perfumaria.dto.dashboard.DistribuicaoCategoriasResponse;
import com.perfumaria.dto.dashboard.TopProdutoResponse;
import com.perfumaria.dto.dashboard.TopProdutosResponse;
import com.perfumaria.dto.dashboard.VendaRecenteResponse;
import com.perfumaria.dto.dashboard.VendasRecentesResponse;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.UsuarioRepository;
import com.perfumaria.repository.VendaRepository;
import com.perfumaria.repository.VendaTotaisProjection;
import com.perfumaria.repository.CategoriaDistribuicaoProjection;
import com.perfumaria.repository.TopProdutoProjection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class DashboardService {

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public DashboardService(VendaRepository vendaRepository, ProdutoRepository produtoRepository,
                            ClienteRepository clienteRepository, UsuarioRepository usuarioRepository) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public DashboardKpisDTO buscarKpis(LocalDate dataInicio, LocalDate dataFim) {
        validarPeriodo(dataInicio, dataFim);
        Organizacao organizacao = obterOrganizacaoDoUsuarioAutenticado();

        VendaTotaisProjection totais = vendaRepository.buscarTotaisDashboard(dataInicio, dataFim);
        double custo = vendaRepository.buscarCustoVendasFinalizadas(dataInicio, dataFim);
        double margem = calcularMargemPercentual(totais.getFaturamentoTotal(), custo);

        VendaTotaisProjection totaisAnteriores = null;
        double margemAnterior = 0.0;
        if (dataInicio != null && dataFim != null) {
            long duracaoDias = ChronoUnit.DAYS.between(dataInicio, dataFim) + 1;
            LocalDate fimAnterior = dataInicio.minusDays(1);
            LocalDate inicioAnterior = fimAnterior.minusDays(duracaoDias - 1);
            totaisAnteriores = vendaRepository.buscarTotaisDashboard(inicioAnterior, fimAnterior);
            double custoAnterior = vendaRepository.buscarCustoVendasFinalizadas(inicioAnterior, fimAnterior);
            margemAnterior = calcularMargemPercentual(totaisAnteriores.getFaturamentoTotal(), custoAnterior);
        }

        double comparacaoVendas = totaisAnteriores == null ? 0.0
                : calcularVariacaoPercentual(totais.getTotalVendas(), totaisAnteriores.getTotalVendas());
        double comparacaoFaturamento = totaisAnteriores == null ? 0.0
                : calcularVariacaoPercentual(totais.getFaturamentoTotal(), totaisAnteriores.getFaturamentoTotal());
        double comparacaoMargem = totaisAnteriores == null ? 0.0
                : calcularVariacaoPercentual(margem, margemAnterior);

        long clientesCadastrados = dataFim == null
                ? clienteRepository.count()
                : clienteRepository.countByDataCadastroLessThanEqual(dataFim);

        return new DashboardKpisDTO(
                new DashboardKpisDTO.VendasPeriodoDTO(totais.getTotalVendas(), comparacaoVendas),
                new DashboardKpisDTO.IndicadorComparativoDTO(totais.getFaturamentoTotal(), comparacaoFaturamento),
                new DashboardKpisDTO.IndicadorComparativoDTO(margem, comparacaoMargem),
                clientesCadastrados,
                produtoRepository.countByOrganizacao_IdOrganizacaoAndEstoqueAtualLessThan(
                    organizacao.getIdOrganizacao(), organizacao.getLimite())
        );
    }

    @Transactional(readOnly = true)
    public EstoqueCriticoResponse buscarEstoqueCritico() {
        Organizacao organizacao = obterOrganizacaoDoUsuarioAutenticado();
        return new EstoqueCriticoResponse(
                produtoRepository.buscarMaisCriticos(
                                organizacao.getIdOrganizacao(), organizacao.getLimite(), PageRequest.of(0, 4))
                        .stream()
                        .map(produto -> new ProdutoCriticoResponse(
                                produto.getIdProduto(),
                                produto.getNome(),
                            produto.getEstoqueAtual()))
                        .toList());
    }

                @Transactional(readOnly = true)
                public VendasRecentesResponse buscarVendasRecentes() {
                List<VendaRecenteResponse> vendas = vendaRepository
                    .findAllByOrderByDataVendaDescIdVendaDesc(PageRequest.of(0, 6))
                    .stream()
                    .map(venda -> new VendaRecenteResponse(
                        venda.getIdVenda(),
                        venda.getCliente().getNome(),
                        BigDecimal.valueOf(venda.getValorTotal()),
                        venda.getDataVenda().atStartOfDay(),
                        venda.getFormaPagamento(),
                        venda.getStatus()))
                    .toList();
                return new VendasRecentesResponse(vendas);
                }

                @Transactional(readOnly = true)
                public DistribuicaoCategoriasResponse buscarDistribuicaoCategorias(LocalDate dataInicio, LocalDate dataFim) {
                validarPeriodo(dataInicio, dataFim);
                List<CategoriaDistribuicaoResponse> categorias = vendaRepository
                    .buscarDistribuicaoCategorias(dataInicio, dataFim)
                    .stream()
                    .map(this::toCategoriaDistribuicaoResponse)
                    .toList();
                BigDecimal totalPeriodo = categorias.stream()
                    .map(CategoriaDistribuicaoResponse::valor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                return new DistribuicaoCategoriasResponse(categorias, totalPeriodo);
                }

                @Transactional(readOnly = true)
                public TopProdutosResponse buscarTopProdutos(LocalDate dataInicio, LocalDate dataFim) {
                validarPeriodo(dataInicio, dataFim);
                AtomicInteger posicao = new AtomicInteger(1);
                List<TopProdutoResponse> produtos = vendaRepository
                    .buscarTopProdutos(dataInicio, dataFim, PageRequest.of(0, 5))
                    .stream()
                    .map(produto -> new TopProdutoResponse(
                        posicao.getAndIncrement(),
                        produto.getProdutoId(),
                        produto.getNomeProduto(),
                        produto.getCategoria(),
                        produto.getQuantidadeVendas()))
                    .toList();
                return new TopProdutosResponse(produtos);
                }

                private CategoriaDistribuicaoResponse toCategoriaDistribuicaoResponse(
                    CategoriaDistribuicaoProjection categoria) {
                return new CategoriaDistribuicaoResponse(
                    categoria.getCategoriaId(),
                    categoria.getCategoria(),
                    BigDecimal.valueOf(categoria.getValor()));
                }

    private double calcularMargemPercentual(double faturamento, double custo) {
        return faturamento == 0.0 ? 0.0 : ((faturamento - custo) / faturamento) * 100.0;
    }

    private double calcularVariacaoPercentual(double atual, double anterior) {
        if (anterior == 0.0) {
            return atual == 0.0 ? 0.0 : 100.0;
        }
        return ((atual - anterior) / Math.abs(anterior)) * 100.0;
    }

    private Organizacao obterOrganizacaoDoUsuarioAutenticado() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao == null || autenticacao.getName() == null) {
            throw new DadosInvalidosException("Usuario nao autenticado");
        }
        Usuario usuario = usuarioRepository.findByEmail(autenticacao.getName())
                .orElseThrow(() -> new DadosInvalidosException("Usuario autenticado nao encontrado"));
        Organizacao organizacao = usuario.getOrganizacao();
        if (organizacao == null || organizacao.getLimite() == null) {
            throw new DadosInvalidosException("Organizacao do usuario nao possui limite de estoque configurado");
        }
        return organizacao;
    }

    private void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new DadosInvalidosException("dataInicio deve ser anterior ou igual a dataFim");
        }
    }
}