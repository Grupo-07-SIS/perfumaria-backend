package com.perfumaria.service;

import java.time.LocalDate;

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
import com.perfumaria.model.Organizacao;
import com.perfumaria.repository.ClienteRepository;
import com.perfumaria.repository.VendaRepository;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private OrganizacaoAutenticadaService organizacaoService;

    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> listar(int page, int size, Integer status, String nome) {
        return listar(page, size, status, nome, null);
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> listar(int page, int size, Integer status, String nome, String busca) {
        validarPaginacao(page, size);
        Specification<Cliente> filtros = Specification.where(null);
        Organizacao organizacao = organizacaoAtual();
        if (organizacao != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("organizacao").get("idOrganizacao"),
                    organizacao.getIdOrganizacao()));
        }
        if (status != null) {
            filtros = filtros.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        String termoBusca = busca != null && !busca.isBlank() ? busca : nome;
        if (termoBusca != null && !termoBusca.isBlank()) {
            String termo = "%" + termoBusca.trim().toLowerCase() + "%";
            filtros = filtros.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("nome")), termo),
                    cb.like(cb.lower(root.get("email")), termo),
                    cb.like(root.get("telefone"), termo)));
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
        validarProprietario(cliente);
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
        cliente.setOrganizacao(organizacaoAtual());
        cliente.setDataCadastro(LocalDate.now());
        cliente.setStatus(1);

        Cliente salvo = clienteRepository.save(cliente);
        ClienteResponseDTO response = ClienteMapper.toResponse(salvo);
        response.setTotalPedidos(contarPedidos(salvo));
        return response;
    }

    @Transactional
    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));
        validarProprietario(cliente);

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
        response.setTotalPedidos(contarPedidos(salvo));
        return response;
    }

    @Transactional
    public void remover(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));
        validarProprietario(cliente);
        cliente.setStatus(0);
        clienteRepository.save(cliente);
    }

    @Transactional
    public ClienteResponseDTO reativar(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado"));
        validarProprietario(cliente);
        cliente.setStatus(1);
        return toResponseComTotalPedidos(clienteRepository.save(cliente));
    }

    private ClienteResponseDTO toResponseComTotalPedidos(Cliente cliente) {
        ClienteResponseDTO response = ClienteMapper.toResponse(cliente);
        response.setTotalPedidos(contarPedidos(cliente));
        return response;
    }

    private int contarPedidos(Cliente cliente) {
        Organizacao organizacao = organizacaoAtual();
        return organizacao == null ? vendaRepository.countByClienteIdCliente(cliente.getIdCliente())
                : vendaRepository.countByClienteIdClienteAndOrganizacao_IdOrganizacao(
                    cliente.getIdCliente(), organizacao.getIdOrganizacao());
    }

    private Organizacao organizacaoAtual() {
        return organizacaoService == null ? null : organizacaoService.obter();
    }

    private void validarProprietario(Cliente cliente) {
        Organizacao organizacao = organizacaoAtual();
        if (organizacao != null && (cliente.getOrganizacao() == null
                || !organizacao.getIdOrganizacao().equals(cliente.getOrganizacao().getIdOrganizacao()))) {
            throw new RecursoNaoEncontradoException("Cliente nao encontrado");
        }
    }
}
