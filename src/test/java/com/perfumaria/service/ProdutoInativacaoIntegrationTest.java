package com.perfumaria.service;

import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoRequestDTO;
import com.perfumaria.dto.decantspreco.DecantsPrecoRequestDTO;
import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.dto.venda.ItemVendaRequestDTO;
import com.perfumaria.dto.venda.VendaRequestDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.model.BodySplashPreco;
import com.perfumaria.model.DecantsPreco;
import com.perfumaria.model.TipoDesconto;
import com.perfumaria.model.TipoVenda;
import com.perfumaria.model.Medida;
import com.perfumaria.repository.BodySplashPrecoRepository;
import com.perfumaria.repository.CategoriaRepository;
import com.perfumaria.repository.DecantsPrecoRepository;
import com.perfumaria.repository.ItensVendaRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.VendaRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "admin@perfumaria.com", roles = "ADMIN")
class ProdutoInativacaoIntegrationTest {

    @Autowired private ProdutoService produtoService;
    @Autowired private DecantsPrecoService decantsService;
    @Autowired private BodySplashPrecoService bodySplashService;
    @Autowired private VendaService vendaService;
    @Autowired private ProdutoRepository produtoRepository;
        @Autowired private OrganizacaoAutenticadaService organizacaoAutenticadaService;
    @Autowired private DecantsPrecoRepository decantsRepository;
    @Autowired private BodySplashPrecoRepository bodySplashRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private VendaRepository vendaRepository;
    @Autowired private ItensVendaRepository itensRepository;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private EntityManager entityManager;

    @Test
    void dashboardIncluiEstoqueNoLimiteEIgnoraProdutosInativos() {
        Long organizacaoId = organizacaoAutenticadaService.obter().getIdOrganizacao();
        long criticosAntes = produtoRepository
                .countByOrganizacao_IdOrganizacaoAndStatusAndEstoqueAtualLessThanEqual(organizacaoId, 1, 10);

        ProdutoRequestDTO noLimite = produtoRequest("Perfume");
        noLimite.setNome("Dashboard estoque no limite");
        noLimite.setEstoqueAtual(10);
        Long noLimiteId = produtoService.criar(noLimite).getId();

        ProdutoRequestDTO abaixoDoLimite = produtoRequest("Perfume");
        abaixoDoLimite.setNome("Dashboard estoque abaixo");
        abaixoDoLimite.setEstoqueAtual(9);
        Long abaixoId = produtoService.criar(abaixoDoLimite).getId();

        ProdutoRequestDTO acimaDoLimite = produtoRequest("Perfume");
        acimaDoLimite.setNome("Dashboard estoque acima");
        acimaDoLimite.setEstoqueAtual(11);
        Long acimaId = produtoService.criar(acimaDoLimite).getId();

        ProdutoRequestDTO inativo = produtoRequest("Perfume");
        inativo.setNome("Dashboard produto inativo");
        inativo.setEstoqueAtual(8);
        Long inativoId = produtoService.criar(inativo).getId();
        produtoRepository.findById(inativoId).orElseThrow().setStatus(0);

        entityManager.flush();
        entityManager.clear();

        assertEquals(criticosAntes + 2, produtoRepository
                .countByOrganizacao_IdOrganizacaoAndStatusAndEstoqueAtualLessThanEqual(organizacaoId, 1, 10));
        var idsCriticos = produtoRepository.buscarMaisCriticos(organizacaoId, 10, PageRequest.of(0, 100))
                .stream().map(produto -> produto.getIdProduto()).toList();
        assertTrue(idsCriticos.contains(noLimiteId));
        assertTrue(idsCriticos.contains(abaixoId));
        assertFalse(idsCriticos.contains(acimaId));
        assertFalse(idsCriticos.contains(inativoId));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Perfume", "Body Splash"})
    void deveInativarDefinitivamentePreservandoVinculosEHistorico(String categoria) {
        ProdutoRequestDTO cadastro = produtoRequest(categoria);
        Long produtoId = produtoService.criar(cadastro).getId();
        Long precoId = criarPrecos(categoria, produtoId);
        int volume = "Perfume".equals(categoria) ? 5 : 10;
        Long itemId = precoId == null ? produtoId : produtoId * 1000 + volume;
        VendaRequestDTO venda = vendaRequest(itemId);
        vendaService.criar(venda);
        entityManager.flush();
        Long vendaId = jdbcTemplate.queryForObject("select max(idVenda) from Venda", Long.class);
        Double custoHistoricoEsperado = "Perfume".equals(categoria) ? 2.5
                : "Body Splash".equals(categoria) ? 5.0 : 50.0;
        Double custoHistorico = jdbcTemplate.queryForObject(
                "select custoTotalSnapshot from ItensVenda where fkVenda = ?", Double.class, vendaId);
        assertEquals(custoHistoricoEsperado, custoHistorico, 0.0001);
        produtoRepository.findById(produtoId).orElseThrow().setPrecoPago(900.0);
        entityManager.flush();
        entityManager.clear();
        assertEquals(custoHistoricoEsperado, jdbcTemplate.queryForObject(
                "select custoTotalSnapshot from ItensVenda where fkVenda = ?", Double.class, vendaId), 0.0001);
        var historicoAntes = vendaService.buscarPorId(vendaId);

        produtoService.remover(produtoId);
        produtoService.remover(produtoId);
        entityManager.flush();
        entityManager.clear();

        var produto = produtoRepository.findById(produtoId).orElseThrow();
        assertEquals(0, produto.getStatus());
        assertEquals(10, produto.getEstoqueAtual());
        assertEquals(cadastro.getNome(), produto.getNome());
        assertEquals(0, produtoService.buscarPorId(produtoId).getStatus());
        assertTrue(produtoService.listar(0, 100, 0, null, cadastro.getNome(), null, null)
                .getContent().stream().anyMatch(p -> p.getId().equals(produtoId)));
        assertTrue(produtoService.listar(0, 100, null, null, cadastro.getNome(), null, null)
                .getContent().stream().noneMatch(p -> p.getId().equals(produtoId)));
        assertTrue(produtoService.buscarPorNome(cadastro.getNome()).stream()
                .noneMatch(p -> p.getId().equals(produtoId)));
        assertTrue(produtoService.buscarPorCategoriaNome("Amadeirados").stream()
                .noneMatch(p -> p.getId().equals(produtoId)));
        assertTrue(vendaService.buscarItensParaVenda(null).stream()
                .noneMatch(p -> p.getId().equals(produtoId) || p.getId() / 1000 == produtoId));

        if ("Perfume".equals(categoria)) {
            DecantsPreco precos = decantsRepository.findById(precoId).orElseThrow();
            assertEquals(0, precos.getStatus());
            assertEquals(produtoId, precos.getPerfume().getIdProduto());
            assertEquals(new BigDecimal("25.00"), precos.getPreco5ml());
            assertThrows(RecursoNaoEncontradoException.class, () -> decantsService.buscarPorId(precoId));
        } else if ("Body Splash".equals(categoria)) {
            BodySplashPreco precos = bodySplashRepository.findById(precoId).orElseThrow();
            assertEquals(0, precos.getStatus());
            assertEquals(produtoId, precos.getProduto().getIdProduto());
            assertEquals(new BigDecimal("25.00"), precos.getPreco10ml());
            assertThrows(RecursoNaoEncontradoException.class, () -> bodySplashService.buscarPorId(precoId));
        } else {
            assertTrue(decantsRepository.findByPerfume_IdProduto(produtoId).isEmpty());
            assertTrue(bodySplashRepository.findByProduto_IdProduto(produtoId).isEmpty());
        }

        var historicoDepois = vendaService.buscarPorId(vendaId);
        var itemAntes = historicoAntes.getItens().get(0);
        var itemDepois = historicoDepois.getItens().get(0);
        assertEquals(historicoAntes.getValorTotal(), historicoDepois.getValorTotal());
        assertEquals(itemAntes.getProdutoNome(), itemDepois.getProdutoNome());
        assertEquals(itemAntes.getValorUnitario(), itemDepois.getValorUnitario());
        assertEquals(itemAntes.getValorTotal(), itemDepois.getValorTotal());
        assertEquals(itemAntes.getTipoItem(), itemDepois.getTipoItem());
        assertEquals(itemAntes.getVolumeMl(), itemDepois.getVolumeMl());
        assertEquals(produtoId, itensRepository.findByVenda(
                vendaRepository.findById(vendaId).orElseThrow()).get(0).getProduto().getIdProduto());

        long totalVendas = vendaRepository.count();
        assertThrows(DadosInvalidosException.class, () -> vendaService.criar(venda));
        assertThrows(DadosInvalidosException.class,
                () -> vendaService.criar(vendaRequest(produtoId)));
        assertEquals(totalVendas, vendaRepository.count());
        assertThrows(DadosInvalidosException.class,
                () -> produtoService.atualizar(produtoId, cadastro));

        Long novoProdutoId = produtoService.criar(cadastro).getId();
        assertNotEquals(produtoId, novoProdutoId);
        assertEquals(1, produtoService.buscarPorId(novoProdutoId).getStatus());
        Long novoPrecoId = criarPrecos(categoria, novoProdutoId);
        if ("Perfume".equals(categoria)) {
            assertNotEquals(precoId, novoPrecoId);
            assertThrows(DadosInvalidosException.class,
                    () -> decantsService.criar(decantRequest(produtoId)));
            assertThrows(DadosInvalidosException.class,
                    () -> decantsService.atualizar(precoId, decantRequest(novoProdutoId)));
        } else if ("Body Splash".equals(categoria)) {
            assertNotEquals(precoId, novoPrecoId);
            assertThrows(DadosInvalidosException.class,
                    () -> bodySplashService.criar(bodySplashRequest(produtoId)));
            assertThrows(DadosInvalidosException.class,
                    () -> bodySplashService.atualizar(precoId, bodySplashRequest(novoProdutoId)));
        }
        vendaService.criar(vendaRequest(novoPrecoId == null
                ? novoProdutoId : novoProdutoId * 1000 + volume));
        assertEquals(totalVendas + 1, vendaRepository.count());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Perfume", "Body Splash"})
    void deveInativarPrecoSemApagarEReativarAoCadastrarNovamente(String categoria) {
        Long produtoId = produtoService.criar(produtoRequest(categoria)).getId();
        Long precoId = criarPrecos(categoria, produtoId);
        Long novoProdutoId = produtoService.criar(produtoRequest(categoria)).getId();
        int volume = "Perfume".equals(categoria) ? 5 : 10;

        if ("Perfume".equals(categoria)) {
            decantsService.remover(precoId);
            decantsService.remover(precoId);
            assertEquals(0, decantsRepository.findById(precoId).orElseThrow().getStatus());
            assertThrows(RecursoNaoEncontradoException.class, () -> decantsService.buscarPorId(precoId));
            assertThrows(DadosInvalidosException.class,
                    () -> decantsService.atualizar(precoId, decantRequest(novoProdutoId)));
        } else {
            bodySplashService.remover(precoId);
            bodySplashService.remover(precoId);
            assertEquals(0, bodySplashRepository.findById(precoId).orElseThrow().getStatus());
            assertThrows(RecursoNaoEncontradoException.class, () -> bodySplashService.buscarPorId(precoId));
            assertThrows(DadosInvalidosException.class,
                    () -> bodySplashService.atualizar(precoId, bodySplashRequest(novoProdutoId)));
        }
        assertEquals(1, produtoService.buscarPorId(produtoId).getStatus());
        assertThrows(DadosInvalidosException.class,
                () -> vendaService.criar(vendaRequest(produtoId * 1000 + volume)));
        assertTrue(vendaService.buscarItensParaVenda(null).stream()
                .noneMatch(p -> p.getId().equals(produtoId * 1000 + volume)));

        // Cadastrar precos de novo reativa o mesmo registro em vez de retornar 409.
        Long reativadoId = "Perfume".equals(categoria)
                ? decantsService.criar(decantRequest(produtoId)).getId()
                : bodySplashService.criar(bodySplashRequest(produtoId)).getId();
        assertEquals(precoId, reativadoId);
        assertEquals(1, "Perfume".equals(categoria)
                ? decantsRepository.findById(precoId).orElseThrow().getStatus()
                : bodySplashRepository.findById(precoId).orElseThrow().getStatus());
        assertTrue(vendaService.buscarItensParaVenda(null).stream()
                .anyMatch(p -> p.getId().equals(produtoId * 1000 + volume)));
    }

    @Test
    void deveInativarVinculoMesmoAposAlteracaoDaCategoria() {
        Long produtoId = produtoService.criar(produtoRequest("Perfume")).getId();
        Long precoId = criarPrecos("Perfume", produtoId);
        ProdutoRequestDTO alteracao = produtoRequest("Perfume");
        alteracao.setFkCategoria(categoriaRepository.findByNomeIgnoreCase("Ambarados")
                .orElseThrow().getIdCategoria());
        produtoService.atualizar(produtoId, alteracao);
        produtoService.remover(produtoId);
        entityManager.flush();
        entityManager.clear();
        assertEquals(0, decantsRepository.findById(precoId).orElseThrow().getStatus());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Perfume", "Body Splash"})
    void deveInativarProdutoSemFracionadosEBloquearNovosVinculos(String categoria) {
        Long produtoId = produtoService.criar(produtoRequest(categoria)).getId();
        produtoService.remover(produtoId);
        assertEquals(0, produtoService.buscarPorId(produtoId).getStatus());
        assertTrue(decantsRepository.findByPerfume_IdProduto(produtoId).isEmpty());
        assertTrue(bodySplashRepository.findByProduto_IdProduto(produtoId).isEmpty());
        if ("Perfume".equals(categoria)) {
            assertThrows(DadosInvalidosException.class,
                    () -> decantsService.criar(decantRequest(produtoId)));
        } else {
            assertThrows(DadosInvalidosException.class,
                    () -> bodySplashService.criar(bodySplashRequest(produtoId)));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"Perfume", "Body Splash"})
    void bancoDeveImpedirExclusaoFisicaDeProdutoComPrecos(String categoria) {
        Long produtoId = produtoService.criar(produtoRequest(categoria)).getId();
        criarPrecos(categoria, produtoId);
        entityManager.flush();
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
                () -> jdbcTemplate.update("delete from Produto where idProduto = ?", produtoId));
    }

    private ProdutoRequestDTO produtoRequest(String categoria) {
        ProdutoRequestDTO request = new ProdutoRequestDTO();
        request.setNome("Produto rastreavel " + categoria);
        request.setMarca("Marca");
        request.setPrecoCompra(50.0);
        request.setPrecoVenda(100.0);
        request.setVolume(100.0);
        request.setMedida(Medida.ML);
        request.setEstoqueAtual(10);
        request.setTipoProduto("Body Splash".equals(categoria) ? "BODY_SPLASH" : "PERFUME");
        request.setFkCategoria(categoriaRepository.findByNomeIgnoreCase("Amadeirados")
                .orElseThrow().getIdCategoria());
        return request;
    }

    @ParameterizedTest
    @ValueSource(strings = {"Perfume", "Body Splash"})
    void deveBuscarSomenteAtivosAntesDaPaginacao(String categoria) {
        ProdutoRequestDTO cadastro = produtoRequest(categoria);
        cadastro.setNome("Filtro ativos exclusivo " + categoria);
        Long produtoInativo = produtoService.criar(cadastro).getId();
        Long precoProdutoInativo = criarPrecos(categoria, produtoInativo);
        // Simule dados legados: preco ativo cujo produto ja esta inativo.
        produtoRepository.findById(produtoInativo).orElseThrow().setStatus(0);

        Long produtoPrecoInativo = produtoService.criar(cadastro).getId();
        Long precoInativo = criarPrecos(categoria, produtoPrecoInativo);
        Long produtoAtivo = produtoService.criar(cadastro).getId();
        Long precoAtivo = criarPrecos(categoria, produtoAtivo);
        if ("Perfume".equals(categoria)) {
            decantsService.remover(precoInativo);
        } else {
            bodySplashService.remover(precoInativo);
        }
        entityManager.flush();
        entityManager.clear();

        String busca = "  FILTRO ATIVOS EXCLUSIVO  ";
        if ("Perfume".equals(categoria)) {
            var pagina = decantsService.listar(0, 1, null, busca);
            assertEquals(1, pagina.getTotalElements());
            assertEquals(1, pagina.getTotalPages());
            assertEquals(precoAtivo, pagina.getContent().get(0).getId());
            assertTrue(decantsService.listar(1, 1, null, busca).isEmpty());
            assertTrue(decantsService.listar(0, 20, produtoInativo).isEmpty());
            assertTrue(decantsService.listar(0, 20, produtoPrecoInativo).isEmpty());
            assertEquals(precoAtivo, decantsService.listar(0, 20, produtoAtivo)
                    .getContent().get(0).getId());
            assertTrue(decantsService.listar(0, 100, null).getContent().stream()
                    .noneMatch(p -> p.getId().equals(precoInativo) || p.getId().equals(precoProdutoInativo)));
            assertThrows(RecursoNaoEncontradoException.class,
                    () -> decantsService.buscarPorId(precoProdutoInativo));
            assertEquals(precoAtivo, decantsService.buscarPorId(precoAtivo).getId());
        } else {
            var pagina = bodySplashService.listar(0, 1, null, busca);
            assertEquals(1, pagina.getTotalElements());
            assertEquals(1, pagina.getTotalPages());
            assertEquals(precoAtivo, pagina.getContent().get(0).getId());
            assertTrue(bodySplashService.listar(1, 1, null, busca).isEmpty());
            assertTrue(bodySplashService.listar(0, 20, produtoInativo).isEmpty());
            assertTrue(bodySplashService.listar(0, 20, produtoPrecoInativo).isEmpty());
            assertEquals(precoAtivo, bodySplashService.listar(0, 20, produtoAtivo)
                    .getContent().get(0).getId());
            assertTrue(bodySplashService.listar(0, 100, null).getContent().stream()
                    .noneMatch(p -> p.getId().equals(precoInativo) || p.getId().equals(precoProdutoInativo)));
            assertThrows(RecursoNaoEncontradoException.class,
                    () -> bodySplashService.buscarPorId(precoProdutoInativo));
            assertEquals(precoAtivo, bodySplashService.buscarPorId(precoAtivo).getId());
        }
    }

    private Long criarPrecos(String categoria, Long produtoId) {
        return switch (categoria) {
            case "Perfume" -> decantsService.criar(decantRequest(produtoId)).getId();
            case "Body Splash" -> bodySplashService.criar(bodySplashRequest(produtoId)).getId();
            default -> null;
        };
    }

    private DecantsPrecoRequestDTO decantRequest(Long produtoId) {
        DecantsPrecoRequestDTO request = new DecantsPrecoRequestDTO();
        request.setPerfumeId(produtoId);
        request.setPreco5ml(new BigDecimal("25.00"));
        return request;
    }

    private BodySplashPrecoRequestDTO bodySplashRequest(Long produtoId) {
        BodySplashPrecoRequestDTO request = new BodySplashPrecoRequestDTO();
        request.setProdutoId(produtoId);
        request.setPreco10ml(new BigDecimal("25.00"));
        return request;
    }

    private VendaRequestDTO vendaRequest(Long produtoId) {
        ItemVendaRequestDTO item = new ItemVendaRequestDTO();
        item.setProdutoId(produtoId);
        item.setQuantidade(1);
        VendaRequestDTO request = new VendaRequestDTO();
        request.setClienteId(1L);
        request.setForma("PIX");
        request.setTipoVenda(TipoVenda.PRESENCIAL);
        request.setTipoDesconto(TipoDesconto.VALOR);
        request.setDesconto(0.0);
        request.setItens(List.of(item));
        return request;
    }
}
