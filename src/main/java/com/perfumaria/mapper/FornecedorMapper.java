package com.perfumaria.mapper;

import com.perfumaria.dto.fornecedor.FornecedorRequestDTO;
import com.perfumaria.dto.fornecedor.FornecedorResponseDTO;
import com.perfumaria.model.Fornecedor;
import com.perfumaria.model.Organizacao;

public class FornecedorMapper {

    public static Fornecedor toEntity(FornecedorRequestDTO dto, Organizacao organizacao) {
        if (dto == null) return null;

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(dto.getNome());
        fornecedor.setCnpj(dto.getCnpj());
        fornecedor.setTelefone(dto.getTelefone());
        fornecedor.setEmail(dto.getEmail());
        fornecedor.setOrganizacao(organizacao);
        fornecedor.setEndereco(EnderecoMapper.toEntity(dto.getEndereco()));
        return fornecedor;
    }

    public static FornecedorResponseDTO toResponse(Fornecedor fornecedor) {
        if (fornecedor == null) return null;

        FornecedorResponseDTO dto = new FornecedorResponseDTO();
        dto.setId(fornecedor.getIdFornecedor());
        dto.setNome(fornecedor.getNome());
        dto.setCnpj(fornecedor.getCnpj());
        dto.setTelefone(fornecedor.getTelefone());
        dto.setEmail(fornecedor.getEmail());

        if (fornecedor.getOrganizacao() != null) {
            dto.setFkOrganizacao(fornecedor.getOrganizacao().getIdOrganizacao());
            dto.setOrganizacaoNome(fornecedor.getOrganizacao().getNome());
        }

        dto.setEndereco(EnderecoMapper.toResponse(fornecedor.getEndereco()));
        return dto;
    }
}
