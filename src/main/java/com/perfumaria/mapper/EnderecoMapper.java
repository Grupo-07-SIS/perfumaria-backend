package com.perfumaria.mapper;

import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import com.perfumaria.model.Endereco;

public class EnderecoMapper {
    
    public static EnderecoResponseDTO toEnderecoResponseDTO(Endereco endereco) {
        EnderecoResponseDTO dto = new EnderecoResponseDTO();
        dto.setId(endereco.getIdEndereco());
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
