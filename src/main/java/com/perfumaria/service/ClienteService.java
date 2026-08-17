package com.perfumaria.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.perfumaria.dto.cliente.ClienteRequestDTO;
import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.exception.TelefoneDuplicadoException;
import com.perfumaria.mapper.ClienteMapper;
import com.perfumaria.mapper.EnderecoMapper;
import com.perfumaria.model.Cliente;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.VendaRepository;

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

    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> listar(int page, int size, Integer status, String nome) {
        validarPaginacao(page, size);
        Specification<Cliente> filtros = Specification.where(null);
        if (status != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (nome != null && !nome.isBlank()) {
            String termo = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), termo));
        }

        return clienteRepository.findAll(filtros, PageRequest.of(page, size, Sort.by("nome").ascending()))
                .map(this::toResponseComTotalPedidos);
    }

    private void validarPaginacao(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new DadosInvalidosException("Paginacao invalida: page deve ser maior ou igual a 0 e size entre 1 e 100");
        }
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));
        return toResponseComTotalPedidos(cliente);
    }

    @Transactional
    public ClienteResponseDTO criar(ClienteRequestDTO request) {
        String email = ClienteMapper.normalizarEmail(request.getEmail());
        if (clienteRepository.existsByTelefone(request.getTelefone())) {
            throw new TelefoneDuplicadoException("Telefone do cliente ja cadastrado");
        }
        if (clienteRepository.existsByEmail(email)) {
            throw new EmailDuplicadoException("Email do cliente ja cadastrado");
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
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));

        if (clienteRepository.existsByTelefoneAndIdClienteNot(request.getTelefone(), id)) {
            throw new TelefoneDuplicadoException("Telefone do cliente ja cadastrado");
        }
        String email = ClienteMapper.normalizarEmail(request.getEmail());
        if (clienteRepository.existsByEmailAndIdClienteNot(email, id)) {
            throw new EmailDuplicadoException("Email do cliente ja cadastrado");
        }

        cliente.setNome(request.getNome());
        cliente.setTelefone(request.getTelefone());
        cliente.setEmail(email);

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
            throw new DadosInvalidosException("Nome para busca e obrigatorio");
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
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));
        cliente.setStatus(0);
        clienteRepository.save(cliente);
    }

    private ClienteResponseDTO toResponseComTotalPedidos(Cliente cliente) {
        ClienteResponseDTO response = ClienteMapper.toResponse(cliente);
        response.setTotalPedidos(vendaRepository.countByClienteIdCliente(cliente.getIdCliente()));
        return response;
    }
}
