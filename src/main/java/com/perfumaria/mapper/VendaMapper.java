package com.perfumaria.mapper;

import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.venda.ItemVendaResponseDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.model.ItensVenda;
import com.perfumaria.model.Produto;
import com.perfumaria.model.Venda;

import java.util.List;

public class VendaMapper {

    private VendaMapper() {
    }

    public static VendaResponseDTO toResponse(Venda venda) {
        VendaResponseDTO dto = new VendaResponseDTO();
        dto.setId(venda.getIdVenda());
        dto.setClienteNome(venda.getCliente() != null ? venda.getCliente().getNome() : null);
        dto.setDataVenda(venda.getDataVenda() != null ? venda.getDataVenda().toString() : null);
        dto.setDataHora(venda.getDataEnvio() != null ? venda.getDataEnvio().toString() : null);
        dto.setStatus(mapStatus(venda.getStatus()));
        dto.setSubtotal(venda.getSubtotal());
        dto.setFrete(venda.getValorFrete());
        dto.setValorTotal(venda.getValorTotal());
        dto.setForma(venda.getTipoVenda());
        dto.setTipo(venda.getTipo());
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
        dto.setProdutoNome(item.getProduto() != null ? item.getProduto().getNome() : null);
        dto.setQuantidade(item.getQuantidade());
        dto.setValorUnitario(item.getProduto() != null ? item.getProduto().getPrecoVenda() : null);
        dto.setValorTotal(item.getPrecoTotal());
        return dto;
    }

    private static String mapStatus(Integer status) {
        if (status == null) return null;
        return switch (status) {
            case 1 -> "ATIVA";
            case 2 -> "FINALIZADA";
            case 3 -> "CANCELADA";
            default -> String.valueOf(status);
        };
    }

    private static Double calcularValorFinal(Venda venda) {
        Double total = venda.getValorTotal() != null ? venda.getValorTotal() : 0.0;
        Double desconto = venda.getDesconto() != null ? venda.getDesconto() : 0.0;
        Double frete = venda.getValorFrete() != null ? venda.getValorFrete() : 0.0;
        return total - desconto + frete;
    }

    public static ProdutoResponseDTO toProdutoResponse(Produto produto) {
        ProdutoResponseDTO dto = new ProdutoResponseDTO();
        dto.setId(produto.getIdProduto());
        dto.setNome(produto.getNome());
        dto.setMarca(produto.getMarca());
        dto.setPrecoVenda(produto.getPrecoVenda());
        return dto;
    }

    public static Integer mapStatusToInt(String status) {
        return switch (status.toUpperCase()) {
            case "ATIVA" -> 1;
            case "FINALIZADA" -> 2;
            case "CANCELADA" -> 3;
            default -> throw new DadosInvalidosException("Status invalido: " + status);
        };
    }
}
