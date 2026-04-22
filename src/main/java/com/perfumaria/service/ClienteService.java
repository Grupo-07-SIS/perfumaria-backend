package com.perfumaria.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.perfumaria.dto.cliente.ClienteRequestDTO;
import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.mapper.ClienteMapper;
import com.perfumaria.mapper.EnderecoMapper;
import com.perfumaria.model.Cliente;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.VendaRepository;
import org.springframework.http.HttpStatus;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listar() {
        return clienteRepository.findAll().stream()
                .map(cliente -> {
                    ClienteResponseDTO response = ClienteMapper.toResponse(cliente);
                    response.setTotalPedidos(vendaRepository.countByClienteIdCliente(cliente.getIdCliente()));
                    return response;
                })
                .toList();
    }

    @Transactional
    public ClienteResponseDTO criar(ClienteRequestDTO request) {
        if (request == null || request.getNome() == null || request.getTelefone() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome e telefone sao obrigatorios");
        }

        if (clienteRepository.existsByTelefone(request.getTelefone())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Telefone do cliente ja cadastrado");
        }

        Cliente cliente = ClienteMapper.toEntity(request);
        cliente.setDataCadastro(LocalDate.now());
        cliente.setStatus(1);

        Cliente salvo = clienteRepository.save(cliente);
        ClienteResponseDTO response = ClienteMapper.toResponse(salvo);
        response.setTotalPedidos(vendaRepository.countByClienteIdCliente(salvo.getIdCliente()));
        return response;
    }

    @Transactional
    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO request) {
        if (request == null || request.getNome() == null || request.getTelefone() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome e telefone sao obrigatorios");
        }

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado"));

        if (clienteRepository.existsByTelefoneAndIdClienteNot(request.getTelefone(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Telefone do cliente ja cadastrado");
        }

        cliente.setNome(request.getNome());
        cliente.setTelefone(request.getTelefone());

        if (request.getEndereco() == null) {
            cliente.setEndereco(null);
        } else if (cliente.getEndereco() == null) {
            cliente.setEndereco(EnderecoMapper.toEntity(request.getEndereco()));
        } else {
            EnderecoMapper.updateEntity(request.getEndereco(), cliente.getEndereco());
        }

        Cliente salvo = clienteRepository.save(cliente);
        ClienteResponseDTO response = ClienteMapper.toResponse(salvo);
        response.setTotalPedidos(vendaRepository.countByClienteIdCliente(salvo.getIdCliente()));
        return response;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome para busca e obrigatorio");
        }

        return clienteRepository.findByNomeContainingIgnoreCase(nome.trim()).stream()
                .map(cliente -> {
                    ClienteResponseDTO response = ClienteMapper.toResponse(cliente);
                    response.setTotalPedidos(vendaRepository.countByClienteIdCliente(cliente.getIdCliente()));
                    return response;
                })
                .toList();
    }

    @Transactional
    public void remover(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado"));
        cliente.setStatus(0);
        clienteRepository.save(cliente);
    }
}
