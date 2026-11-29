package com.perfumaria.mapper;

import java.time.LocalDate;
import java.time.ZoneId;

import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.produto.ProdutoSelectDTO;
import com.perfumaria.model.Categoria;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.Produto;

public class ProdutoMapper {

    public static Produto toEntity(ProdutoRequestDTO dto, Categoria categoria, Organizacao organizacao) {
        if (dto == null) return null;

        Produto produto = new Produto();
        produto.setNome(dto.getNome());
        produto.setMarca(dto.getMarca());
        produto.setPrecoVenda(dto.getPrecoVenda());
        produto.setPrecoPago(dto.getPrecoCompra());
        produto.setVolume(dto.getVolume());
        produto.setGenero(dto.getGenero());
        produto.setMedida(dto.getMedida());
        produto.setEstoqueAtual(dto.getEstoqueAtual() == null ? 0 : dto.getEstoqueAtual());
        produto.setCategoria(categoria);
        produto.setDataCadastro(LocalDate.now(ZoneId.of("America/Sao_Paulo")));
        produto.setOrganizacao(organizacao);
        produto.setStatus(1);
        return produto;
    }

    public static ProdutoResponseDTO toResponse(Produto produto) {
        if (produto == null) return null;

        ProdutoResponseDTO dto = new ProdutoResponseDTO();
        dto.setId(produto.getIdProduto());
        dto.setNome(produto.getNome());
        dto.setMarca(produto.getMarca());
        dto.setPrecoVenda(produto.getPrecoVenda());
        dto.setPrecoCompra(produto.getPrecoPago());
        dto.setVolume(produto.getVolume());
        dto.setGenero(produto.getGenero());
        dto.setMedida(produto.getMedida());
        dto.setTipoProduto(produto.getTipoProduto() == null ? null : produto.getTipoProduto().getCodigo());
        dto.setEstoqueAtual(produto.getEstoqueAtual());
        dto.setStatus(produto.getStatus());
        dto.setDataCadastro(produto.getDataCadastro().toString());
        dto.setFkCategoria(produto.getCategoria().getIdCategoria());
        dto.setCategoriaNome(produto.getCategoria().getNome());
        dto.setFkOrganizacao(produto.getOrganizacao().getIdOrganizacao());
        dto.setOrganizacaoNome(produto.getOrganizacao().getNome());
        dto.setMargem(calcularMargem(produto.getPrecoVenda(), produto.getPrecoPago()));
        return dto;
    }

    public static ProdutoSelectDTO toSelectDTO(Produto produto) {
        if (produto == null) return null;

        ProdutoSelectDTO dto = new ProdutoSelectDTO();
        dto.setId(produto.getIdProduto());
        dto.setNome(produto.getNome());
        return dto;
    }

    private static Double calcularMargem(Double precoVenda, Double precoCompra) {
        if (precoVenda == null || precoCompra == null || precoCompra == 0.0) {
            return null;
        }
        return ((precoVenda - precoCompra) / precoCompra) * 100.0;
    }
}
