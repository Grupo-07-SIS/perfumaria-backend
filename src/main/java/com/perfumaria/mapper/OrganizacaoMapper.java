package com.perfumaria.mapper;

import com.perfumaria.dto.organizacao.OrganizacaoResponseDTO;
import com.perfumaria.model.Organizacao;

public class OrganizacaoMapper {

    private OrganizacaoMapper() {
    }

    public static OrganizacaoResponseDTO toResponse(Organizacao organizacao) {
        if (organizacao == null) {
            return null;
        }
        OrganizacaoResponseDTO dto = new OrganizacaoResponseDTO();
        dto.setIdOrganizacao(organizacao.getIdOrganizacao());
        dto.setNome(organizacao.getNome());
        dto.setLimite(organizacao.getLimite());
        return dto;
    }
}
