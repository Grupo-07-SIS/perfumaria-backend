package com.perfumaria.dto.relatorio;

import com.perfumaria.dto.dashboard.ProdutoParadoDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;

import java.util.List;

public class RelatorioEstoqueDTO {

    private List<ProdutoResponseDTO> produtosEstoqueCritico;
    private List<ProdutoParadoDTO> produtosSemMovimentacao;
    private Integer quantidadeTotalEstoque;

    public List<ProdutoResponseDTO> getProdutosEstoqueCritico() { return produtosEstoqueCritico; }
    public void setProdutosEstoqueCritico(List<ProdutoResponseDTO> produtosEstoqueCritico) { this.produtosEstoqueCritico = produtosEstoqueCritico; }

    public List<ProdutoParadoDTO> getProdutosSemMovimentacao() { return produtosSemMovimentacao; }
    public void setProdutosSemMovimentacao(List<ProdutoParadoDTO> produtosSemMovimentacao) { this.produtosSemMovimentacao = produtosSemMovimentacao; }

    public Integer getQuantidadeTotalEstoque() { return quantidadeTotalEstoque; }
    public void setQuantidadeTotalEstoque(Integer quantidadeTotalEstoque) { this.quantidadeTotalEstoque = quantidadeTotalEstoque; }
}
