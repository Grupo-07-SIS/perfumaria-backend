package com.perfumaria.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.mapper.ClienteMapper;
import com.perfumaria.model.Endereco;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.EnderecoRepository;
import com.perfumaria.repository.VendaRepository;

@Service
public class ClienteService {
    
    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EnderecoRepository enderecoRepository;

    @Autowired
    private VendaRepository vendaRepository;

    public List<ClienteResponseDTO> listar() {
        List<ClienteResponseDTO> clientes = clienteRepository.findAll().stream()
            .map(cliente -> {
                List<Endereco> enderecos = enderecoRepository.findByClienteIdCliente(cliente.getIdCliente());
                Integer totalPedidos = vendaRepository.countByClienteIdCliente(cliente.getIdCliente());
                return ClienteMapper.toClienteResponseDTO(cliente, enderecos, totalPedidos);
            })
            .toList();
        
        return clientes;
    }
}
