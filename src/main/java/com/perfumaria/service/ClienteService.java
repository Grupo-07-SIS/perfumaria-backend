package com.perfumaria.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

    private static final List<String> CAMPOS_ORDENACAO_PERMITIDOS =
            List.of("idCliente", "nome", "email", "dataCadastro", "status");

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listar() {
        return clienteRepository.findAll().stream()
                .map(this::toResponseComTotalPedidos)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> listar(int page, int size, String nome, Integer status, String sort) {
        Pageable pageable = construirPageable(page, size, sort);

        Specification<Cliente> spec = Specification.where(null);

        if (nome != null && !nome.isBlank()) {
            String termo = "%" + nome.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), termo));
        }

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        Page<Cliente> resultado = clienteRepository.findAll(spec, pageable);
        List<ClienteResponseDTO> conteudo = resultado.getContent().stream()
                .map(this::toResponseComTotalPedidos)
                .toList();

        return new PageImpl<>(conteudo, pageable, resultado.getTotalElements());
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));
        return toResponseComTotalPedidos(cliente);
    }

    @Transactional
    public ClienteResponseDTO criar(ClienteRequestDTO request) {
        String email = normalizarEmail(request.getEmail());

        if (request.getTelefone() != null && clienteRepository.existsByTelefone(request.getTelefone())) {
            throw new TelefoneDuplicadoException("Telefone do cliente ja cadastrado");
        }
        if (clienteRepository.existsByEmail(email)) {
            throw new EmailDuplicadoException("Email do cliente ja cadastrado");
        }

        Cliente cliente = ClienteMapper.toEntity(request);
        cliente.setEmail(email);
        cliente.setDataCadastro(LocalDate.now());
        cliente.setStatus(1);

        Cliente salvo = clienteRepository.save(cliente);
        return toResponseComTotalPedidos(salvo);
    }

    @Transactional
    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));

        String email = normalizarEmail(request.getEmail());

        if (request.getTelefone() != null && clienteRepository.existsByTelefoneAndIdClienteNot(request.getTelefone(), id)) {
            throw new TelefoneDuplicadoException("Telefone do cliente ja cadastrado");
        }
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
        return toResponseComTotalPedidos(salvo);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadosInvalidosException("Nome para busca e obrigatorio");
        }

        return clienteRepository.findByNomeContainingIgnoreCase(nome.trim()).stream()
                .map(this::toResponseComTotalPedidos)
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

    private String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new DadosInvalidosException("Email do cliente e obrigatorio");
        }
        return email.trim().toLowerCase();
    }

    private Pageable construirPageable(int page, int size, String sort) {
        int pagina = Math.max(page, 0);
        int tamanho = size <= 0 ? 20 : Math.min(size, 100);

        if (sort == null || sort.isBlank()) {
            return PageRequest.of(pagina, tamanho, Sort.by(Sort.Direction.ASC, "idCliente"));
        }

        String[] partes = sort.split(",");
        String campo = partes[0].trim();
        String direcao = partes.length > 1 ? partes[1].trim() : "asc";

        if (!CAMPOS_ORDENACAO_PERMITIDOS.contains(campo)) {
            throw new DadosInvalidosException("Campo de ordenacao invalido: " + campo);
        }

        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(direcao);
        } catch (IllegalArgumentException ex) {
            throw new DadosInvalidosException("Direcao de ordenacao invalida: " + direcao);
        }

        return PageRequest.of(pagina, tamanho, Sort.by(direction, campo));
    }
}
