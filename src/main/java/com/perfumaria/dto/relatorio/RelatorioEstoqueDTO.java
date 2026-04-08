package com.perfumaria.dto.relatorio;

import com.perfumaria.dto.dashboard.ProdutoParadoDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Relatório de estoque")
public class RelatorioEstoqueDTO {

    @Schema(description = "Produtos com estoque crítico")
    private List<ProdutoResponseDTO> produtosEstoqueCritico;

    @Schema(description = "Produtos sem movimentação")
    private List<ProdutoParadoDTO> produtosSemMovimentacao;

    @Schema(description = "Quantidade total em estoque", example = "1500")
    private Integer quantidadeTotalEstoque;

    public List<ProdutoResponseDTO> getProdutosEstoqueCritico() { return produtosEstoqueCritico; }
    public void setProdutosEstoqueCritico(List<ProdutoResponseDTO> produtosEstoqueCritico) { this.produtosEstoqueCritico = produtosEstoqueCritico; }

    public List<ProdutoParadoDTO> getProdutosSemMovimentacao() { return produtosSemMovimentacao; }
    public void setProdutosSemMovimentacao(List<ProdutoParadoDTO> produtosSemMovimentacao) { this.produtosSemMovimentacao = produtosSemMovimentacao; }

    public Integer getQuantidadeTotalEstoque() { return quantidadeTotalEstoque; }
    public void setQuantidadeTotalEstoque(Integer quantidadeTotalEstoque) { this.quantidadeTotalEstoque = quantidadeTotalEstoque; }
}
