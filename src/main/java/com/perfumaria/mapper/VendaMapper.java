package com.perfumaria.mapper;

import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.venda.ItemVendaResponseDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
import com.perfumaria.model.ItensVenda;
import com.perfumaria.model.Produto;
import com.perfumaria.model.TipoDesconto;
import com.perfumaria.model.Venda;

import java.util.List;

public class VendaMapper {

    private VendaMapper() {
    }

    public static VendaResponseDTO toResponse(Venda venda) {
        VendaResponseDTO dto = new VendaResponseDTO();
        dto.setId(venda.getIdVenda());
        dto.setClienteNome(venda.getCliente() != null ? venda.getCliente().getNome() : null);
        dto.setDataHoraVenda(venda.getDataHoraVenda() != null ? venda.getDataHoraVenda().toString() : null);
        dto.setStatus(venda.getStatus());
        dto.setTipoVenda(venda.getTipoVenda());
        dto.setCanalVendaOnline(venda.getCanalVendaOnline());
        dto.setTipoDesconto(venda.getTipoDesconto());
        dto.setDesconto(venda.getDesconto());
        dto.setSubtotal(venda.getSubtotal());
        dto.setFrete(venda.getValorFrete());
        dto.setValorTotal(venda.getValorTotal());
        dto.setForma(venda.getFormaPagamento());
        dto.setCodigoRastreio(venda.getCodigoRastreio());
        dto.setValorFinal(calcularValorFinal(venda));
        return dto;
    }

    public static VendaResponseDTO toResponseComItens(Venda venda, List<ItensVenda> itens) {
        VendaResponseDTO dto = toResponse(venda);
        dto.setItens(itens.stream().map(VendaMapper::toItemResponse).toList());
        return dto;
    }

    public static ItemVendaResponseDTO toItemResponse(ItensVenda item) {
        ItemVendaResponseDTO dto = new ItemVendaResponseDTO();
        dto.setProdutoNome(item.getNomeItem() != null ? item.getNomeItem() : (item.getProduto() != null ? item.getProduto().getNome() : null));
        dto.setCategoriaNome(item.getProduto() != null && item.getProduto().getCategoria() != null
            ? item.getProduto().getCategoria().getNome() : null);
        dto.setQuantidade(item.getQuantidade());
        dto.setValorUnitario(item.getValorUnitario() != null ? item.getValorUnitario() : (item.getProduto() != null ? item.getProduto().getPrecoVenda() : null));
        dto.setValorTotal(item.getPrecoTotal());
        dto.setTipoItem(item.getTipoItem());
        dto.setVolumeMl(item.getVolumeMl());
        return dto;
    }

    public static Double calcularValorFinal(Venda venda) {
        Double total = venda.getValorTotal() != null ? venda.getValorTotal() : 0.0;
        Double desconto = venda.getDesconto() != null ? venda.getDesconto() : 0.0;
        Double frete = venda.getValorFrete() != null ? venda.getValorFrete() : 0.0;
        double valorDesconto = venda.getTipoDesconto() == TipoDesconto.PERCENTUAL
                ? total * desconto / 100
                : desconto;
        return total - valorDesconto + frete;
    }

    public static ProdutoResponseDTO toProdutoResponse(Produto produto) {
        ProdutoResponseDTO dto = new ProdutoResponseDTO();
        dto.setId(produto.getIdProduto());
        dto.setNome(produto.getNome());
        dto.setMarca(produto.getMarca());
        dto.setPrecoVenda(produto.getPrecoVenda());
        dto.setTipoProduto(produto.getTipoProduto() != null ? produto.getTipoProduto().getCodigo() : null);
        return dto;
    }

}
