package com.perfumaria.mapper;

import com.perfumaria.dto.decantspreco.DecantsPrecoRequestDTO;
import com.perfumaria.dto.decantspreco.DecantsPrecoResponseDTO;
import com.perfumaria.model.DecantsPreco;
import com.perfumaria.model.Produto;

public class DecantsPrecoMapper {

    private DecantsPrecoMapper() {
    }

    public static DecantsPreco toEntity(DecantsPrecoRequestDTO request, Produto perfume) {
        DecantsPreco entity = new DecantsPreco();
        atualizarEntity(entity, request, perfume);
        return entity;
    }

    public static void atualizarEntity(DecantsPreco entity, DecantsPrecoRequestDTO request, Produto perfume) {
        entity.setPerfume(perfume);
        entity.setPreco2ml(request.getPreco2ml());
        entity.setPreco3ml(request.getPreco3ml());
        entity.setPreco5ml(request.getPreco5ml());
        entity.setPreco10ml(request.getPreco10ml());
    }

    public static DecantsPrecoResponseDTO toResponse(DecantsPreco entity) {
        DecantsPrecoResponseDTO dto = new DecantsPrecoResponseDTO();
        dto.setId(entity.getId());
        dto.setStatus(entity.getStatus());
        if (entity.getPerfume() != null) {
            dto.setPerfumeId(entity.getPerfume().getIdProduto());
            dto.setPerfumeNome(entity.getPerfume().getNome());
        }
        dto.setPreco2ml(entity.getPreco2ml());
        dto.setPreco3ml(entity.getPreco3ml());
        dto.setPreco5ml(entity.getPreco5ml());
        dto.setPreco10ml(entity.getPreco10ml());
        return dto;
    }
}