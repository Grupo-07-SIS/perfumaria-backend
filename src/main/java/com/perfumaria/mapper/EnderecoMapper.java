package com.perfumaria.mapper;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import com.perfumaria.model.Endereco;

public class EnderecoMapper {

    public static Endereco toEntity(EnderecoRequestDTO dto) {
        if (dto == null) return null;

        Endereco endereco = new Endereco();
        updateEntity(dto, endereco);
        return endereco;
    }

    public static void updateEntity(EnderecoRequestDTO dto, Endereco endereco) {
        if (dto == null || endereco == null) return;

        endereco.setLogradouro(dto.getLogradouro());
        endereco.setNumero(dto.getNumero());
        endereco.setComplemento(dto.getComplemento());
        endereco.setCep(dto.getCep());
        endereco.setBairro(dto.getBairro());
        endereco.setCidade(dto.getCidade());
        endereco.setUf(dto.getUf());
    }

    public static EnderecoResponseDTO toResponse(Endereco endereco) {
        if (endereco == null) return null;

        EnderecoResponseDTO dto = new EnderecoResponseDTO();
        dto.setId(endereco.getId());
        dto.setLogradouro(endereco.getLogradouro());
        dto.setNumero(endereco.getNumero());
        dto.setComplemento(endereco.getComplemento());
        dto.setCep(endereco.getCep());
        dto.setBairro(endereco.getBairro());
        dto.setCidade(endereco.getCidade());
        dto.setUf(endereco.getUf());
        return dto;
    }
}
