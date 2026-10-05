package com.perfumaria.service;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioResponseDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.FuncionarioMapper;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.TipoUsuario;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.FuncionarioRepository;
import com.perfumaria.repository.OrganizacaoRepository;
import com.perfumaria.repository.TipoUsuarioRepository;
import com.perfumaria.repository.UsuarioRepository;

@Service
public class FuncionarioService {

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;

    @Autowired
    private OrganizacaoRepository organizacaoRepository;

        @Autowired
        private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<FuncionarioResponseDTO> listar(String nome) {
                return listar(nome, null);
        }

        public List<FuncionarioResponseDTO> listar(String nome, String busca) {
                List<Usuario> funcionarios;
                if (busca != null && !busca.isBlank()) {
                        funcionarios = funcionarioRepository.buscar(busca.trim());
                } else if (nome != null && !nome.isBlank()) {
                        funcionarios = funcionarioRepository.findAllByTipoUsuarioIsNotNullAndNomeContainingIgnoreCase(nome.trim());
                } else {
                        funcionarios = funcionarioRepository.findAllByTipoUsuarioIsNotNull();
                }

        return funcionarios
                .stream()
                .map(FuncionarioMapper::toResponseDTO)
                .toList();
    }

    public FuncionarioResponseDTO buscarPorId(UUID id) {
        Usuario usuario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado"));
        return FuncionarioMapper.toResponseDTO(usuario);
    }

    public FuncionarioResponseDTO criar(FuncionarioRequestDTO request) {
        if (funcionarioRepository.existsByEmail(request.getEmail())) {
            throw new EmailDuplicadoException("Email já cadastrado");
        }

        TipoUsuario tipoUsuario = tipoUsuarioRepository.findById(request.getFkTipoUsuario())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de usuário não encontrado"));

        Organizacao organizacao = resolverOrganizacao(request.getFkOrganizacao());

        String senhaCriptografada = passwordEncoder.encode(request.getSenha());

        Usuario usuario = FuncionarioMapper.toEntity(request, tipoUsuario, organizacao, senhaCriptografada);
        Usuario salvo = funcionarioRepository.save(usuario);

        return FuncionarioMapper.toResponseDTO(salvo);
    }

    public FuncionarioResponseDTO atualizar(UUID id, FuncionarioRequestDTO request) {
        validarPermissaoAdministrativaSeAutenticado();

        Usuario usuario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado"));

        if (!usuario.getEmail().equals(request.getEmail())
                && funcionarioRepository.existsByEmail(request.getEmail())) {
            throw new EmailDuplicadoException("Email já cadastrado");
        }

        TipoUsuario tipoUsuario = tipoUsuarioRepository.findById(request.getFkTipoUsuario())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de usuário não encontrado"));

        Organizacao organizacao = usuario.getOrganizacao();
        if (organizacao == null) {
            Organizacao autenticada = usuarioAutenticado() != null ? usuarioAutenticado().getOrganizacao() : null;
            if (autenticada != null) {
                organizacao = autenticada;
            }
        }

        String senhaCriptografada = request.getSenha() != null && !request.getSenha().isBlank()
                ? passwordEncoder.encode(request.getSenha())
                : null;

        FuncionarioMapper.updateEntity(usuario, request, tipoUsuario, organizacao, senhaCriptografada);
        Usuario salvo = funcionarioRepository.save(usuario);

        return FuncionarioMapper.toResponseDTO(salvo);
    }

    public void remover(UUID id) {
        if (!funcionarioRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }

        validarPermissaoAdministrativaSeAutenticado();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !"anonymousUser".equals(authentication.getName())) {
            Usuario usuarioLogado = usuarioRepository.findByEmail(authentication.getName()).orElse(null);
            if (usuarioLogado != null && usuarioLogado.getIdUsuario() != null
                    && usuarioLogado.getIdUsuario().equals(id)) {
                throw new DadosInvalidosException("Você não pode remover seu próprio usuário administrador");
            }
        }

        funcionarioRepository.deleteById(id);
    }

    private Organizacao resolverOrganizacao(Long idOrganizacao) {
        Usuario usuarioAutenticado = usuarioAutenticado();
        if (usuarioAutenticado != null) {
            if (usuarioAutenticado.getOrganizacao() == null) {
                throw new RecursoNaoEncontradoException("Organização do usuário autenticado não encontrada");
            }
            return usuarioAutenticado.getOrganizacao();
        }
        if (idOrganizacao == null) {
            throw new RecursoNaoEncontradoException("Organização não encontrada");
        }
        return organizacaoRepository.findById(idOrganizacao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Organização não encontrada"));
    }

    private Usuario usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName()) || authentication.getName().isBlank()) {
            return null;
        }
        return usuarioRepository.findByEmail(authentication.getName()).orElse(null);
    }

    private void validarPermissaoAdministrativaSeAutenticado() {
        Usuario usuarioLogado = usuarioAutenticado();
        if (usuarioLogado == null) {
            return;
        }
        if (usuarioLogado.getTipoUsuario() == null
                || !"ADMIN".equalsIgnoreCase(usuarioLogado.getTipoUsuario().getFuncao())) {
            throw new AccessDeniedException("Acesso negado: somente administradores podem gerenciar funcionários");
        }
    }
}
