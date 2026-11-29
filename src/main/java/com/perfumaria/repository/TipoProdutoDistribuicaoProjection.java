package com.perfumaria.repository;

import com.perfumaria.model.TipoItemVenda;

public interface TipoProdutoDistribuicaoProjection {
    TipoItemVenda getTipoItem();
    String getTipoProduto();
    Double getValor();
}
