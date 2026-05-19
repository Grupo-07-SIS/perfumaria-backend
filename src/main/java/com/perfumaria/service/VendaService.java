package com.perfumaria.service;

import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.venda.ItemVendaRequestDTO;
import com.perfumaria.dto.venda.VendaPatchRequestDTO;
import com.perfumaria.dto.venda.VendaRequestDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.VendaMapper;
import com.perfumaria.model.Cliente;
import com.perfumaria.model.ItensVenda;
import com.perfumaria.model.Produto;
import com.perfumaria.model.Venda;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.ItensVendaRepository;
import com.perfumaria.repository.ProdutoRepository;
import com.perfumaria.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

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

    @Transactional(readOnly = true)
    public List<VendaResponseDTO> listar() {
        return vendaRepository.findAll().stream()
                .map(VendaMapper::toResponse)
                .toList();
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

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));

        Venda venda = new Venda();
        venda.setCliente(cliente);
        venda.setDataVenda(LocalDate.now());
        venda.setTipoVenda(request.getForma());
        venda.setTipo(request.getTipo());
        venda.setDesconto(request.getDesconto());
        venda.setStatus(1);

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
            venda.setStatus(VendaMapper.mapStatusToInt(request.getStatus()));
        }
        if (request.getTipoPagamento() != null) {
            venda.setTipoVenda(request.getTipoPagamento());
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
        return vendaRepository.findByClienteNomeContainingIgnoreCase(nomeCliente).stream()
                .map(VendaMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarItensParaVenda(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome).stream()
                .map(VendaMapper::toProdutoResponse)
                .toList();
    }
}
