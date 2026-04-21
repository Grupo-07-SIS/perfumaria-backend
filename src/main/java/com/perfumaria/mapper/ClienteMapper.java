package com.perfumaria.mapper;

import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import com.perfumaria.model.Cliente;
import com.perfumaria.model.Endereco;

import java.util.List;

public class ClienteMapper {

    public static ClienteResponseDTO toClienteResponseDTO(Cliente cliente, List<Endereco> enderecos, Integer totalPedidos) {
        ClienteResponseDTO dto = new ClienteResponseDTO();
        dto.setId(cliente.getIdCliente());
        dto.setNome(cliente.getNome());
        dto.setTelefone(cliente.getTelefone());
        dto.setDataCadastro(cliente.getDataCadastro());

        List<EnderecoResponseDTO> enderecoDTOs = enderecos.stream()
                .map(endereco -> EnderecoMapper.toEnderecoResponseDTO(endereco))
                .toList();
        dto.setEnderecos(enderecoDTOs);
        dto.setTotalPedidos(totalPedidos);
        return dto;
    }

    public static Cliente toCliente(ClienteResponseDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(dto.getId());
        cliente.setNome(dto.getNome());
        cliente.setTelefone(dto.getTelefone());
        cliente.setDataCadastro(dto.getDataCadastro());
        return cliente;
    }
}
