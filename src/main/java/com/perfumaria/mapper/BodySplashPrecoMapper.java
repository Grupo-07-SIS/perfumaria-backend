package com.perfumaria.mapper;

import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoRequestDTO;
import com.perfumaria.dto.bodysplashpreco.BodySplashPrecoResponseDTO;
import com.perfumaria.model.BodySplashPreco;
import com.perfumaria.model.Produto;

public class BodySplashPrecoMapper {

    private BodySplashPrecoMapper() {
    }

    public static BodySplashPreco toEntity(BodySplashPrecoRequestDTO request, Produto produto) {
        BodySplashPreco entity = new BodySplashPreco();
        entity.setProduto(produto);
        entity.setPreco10ml(request.getPreco10ml());
        entity.setPreco15ml(request.getPreco15ml());
        entity.setPreco20ml(request.getPreco20ml());
        entity.setPreco25ml(request.getPreco25ml());
        entity.setPreco30ml(request.getPreco30ml());
        return entity;
    }

    public static void atualizarEntity(BodySplashPreco entity, BodySplashPrecoRequestDTO request, Produto produto) {
        entity.setProduto(produto);
        entity.setPreco10ml(request.getPreco10ml());
        entity.setPreco15ml(request.getPreco15ml());
        entity.setPreco20ml(request.getPreco20ml());
        entity.setPreco25ml(request.getPreco25ml());
        entity.setPreco30ml(request.getPreco30ml());
    }

    public static BodySplashPrecoResponseDTO toResponse(BodySplashPreco entity) {
        BodySplashPrecoResponseDTO dto = new BodySplashPrecoResponseDTO();
        dto.setId(entity.getId());
        if (entity.getProduto() != null) {
            dto.setProdutoId(entity.getProduto().getIdProduto());
            dto.setNomeProduto(entity.getProduto().getNome());
        }
        dto.setPreco10ml(entity.getPreco10ml());
        dto.setPreco15ml(entity.getPreco15ml());
        dto.setPreco20ml(entity.getPreco20ml());
        dto.setPreco25ml(entity.getPreco25ml());
        dto.setPreco30ml(entity.getPreco30ml());
        return dto;
    }
}
