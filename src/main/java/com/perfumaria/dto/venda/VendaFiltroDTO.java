package com.perfumaria.dto.venda;

import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.TipoVenda;

public record VendaFiltroDTO(
        TipoVenda tipoVenda,
        Boolean vendaFinalizada,
        Boolean vendaCancelada,
        CanalVendaOnline canalVendaOnline,
        String nomeCliente,
        String busca,
        String formaPagamento,
        boolean excluirPendentes) {
}
