package com.perfumaria.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
@Transactional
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

    @Autowired
    private OrganizacaoAutenticadaService organizacaoAutenticadaService;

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

        Organizacao organizacao = organizacaoAtual().orElse(null);
        Usuario usuarioLogado = usuarioAutenticado();
        boolean dono = usuarioLogado != null && ehDonoDaOrganizacao(usuarioLogado);
        return funcionarios.stream()
                .filter(funcionario -> pertenceAOrganizacao(funcionario, organizacao))
            .filter(funcionario -> dono || funcionario.getTipoUsuario() != null
                && !"ADMIN".equalsIgnoreCase(funcionario.getTipoUsuario().getFuncao()))
                .map(FuncionarioMapper::toResponseDTO)
                .toList();
    }

    public FuncionarioResponseDTO buscarPorId(UUID id) {
        Usuario usuario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado"));
        validarOrganizacao(usuario, organizacaoAtual().orElse(null));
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
        Usuario usuarioLogado = validarPermissaoAdministrativaSeAutenticado();

        Usuario usuario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado"));
        validarOrganizacao(usuario, organizacaoDoUsuario(usuarioLogado));
        boolean dono = ehDonoDaOrganizacao(usuario);
        if (dono && (usuarioLogado == null || !usuario.getIdUsuario().equals(usuarioLogado.getIdUsuario()))) {
            throw new AccessDeniedException("O dono da organizacao nao pode ser editado por outro administrador");
        }

        if (!usuario.getEmail().equalsIgnoreCase(request.getEmail())
                && funcionarioRepository.existsByEmail(request.getEmail())) {
            throw new EmailDuplicadoException("Email já cadastrado");
        }

        TipoUsuario tipoUsuario = tipoUsuarioRepository.findById(request.getFkTipoUsuario())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de usuário não encontrado"));
        if (dono && !"ADMIN".equalsIgnoreCase(tipoUsuario.getFuncao())) {
            throw new DadosInvalidosException("O dono da organizacao deve permanecer administrador");
        }

        Organizacao organizacao = usuario.getOrganizacao();

        String senhaCriptografada = request.getSenha() != null && !request.getSenha().isBlank()
                ? passwordEncoder.encode(request.getSenha())
                : null;

        FuncionarioMapper.updateEntity(usuario, request, tipoUsuario, organizacao, senhaCriptografada);
        Usuario salvo = funcionarioRepository.save(usuario);

        return FuncionarioMapper.toResponseDTO(salvo);
    }

    public void remover(UUID id) {
        Usuario usuarioLogado = validarPermissaoAdministrativaSeAutenticado();
        Usuario funcionario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado"));
        validarOrganizacao(funcionario, organizacaoDoUsuario(usuarioLogado));

        if (usuarioLogado != null && usuarioLogado.getIdUsuario() != null
                && usuarioLogado.getIdUsuario().equals(id)) {
            throw new DadosInvalidosException("Você não pode remover seu próprio usuário administrador");
        }
        if (ehDonoDaOrganizacao(funcionario)) {
            throw new AccessDeniedException("O dono da organizacao nao pode ser excluido");
        }

        funcionarioRepository.delete(funcionario);
    }

    private boolean ehDonoDaOrganizacao(Usuario usuario) {
        Organizacao organizacao = usuario.getOrganizacao();
        return organizacao != null && organizacao.getDono() != null
                && usuario.getIdUsuario().equals(organizacao.getDono().getIdUsuario());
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

    private Optional<Organizacao> organizacaoAtual() {
        if (organizacaoAutenticadaService != null) {
            return Optional.ofNullable(organizacaoAutenticadaService.obterSeAutenticado())
                    .orElseGet(Optional::empty);
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()
                || "anonymousUser".equals(authentication.getName())) {
            return Optional.empty();
        }
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new DadosInvalidosException("Usuario autenticado nao encontrado"));
        if (usuario.getOrganizacao() == null) {
            throw new DadosInvalidosException("Usuario autenticado nao possui organizacao");
        }
        return Optional.of(usuario.getOrganizacao());
    }

    private boolean pertenceAOrganizacao(Usuario usuario, Organizacao organizacao) {
        return organizacao == null || usuario.getOrganizacao() != null
                && organizacao.getIdOrganizacao().equals(usuario.getOrganizacao().getIdOrganizacao());
    }

    private void validarOrganizacao(Usuario usuario, Organizacao organizacao) {
        if (!pertenceAOrganizacao(usuario, organizacao)) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
    }

    private Organizacao organizacaoDoUsuario(Usuario usuario) {
        if (usuario == null) return null;
        if (usuario.getOrganizacao() == null) {
            throw new RecursoNaoEncontradoException("Organização do usuário autenticado não encontrada");
        }
        return usuario.getOrganizacao();
    }

    private Usuario validarPermissaoAdministrativaSeAutenticado() {
        Usuario usuarioLogado = usuarioAutenticado();
        if (usuarioLogado == null) {
            return null;
        }
        if (usuarioLogado.getTipoUsuario() == null
                || !"ADMIN".equalsIgnoreCase(usuarioLogado.getTipoUsuario().getFuncao())) {
            throw new AccessDeniedException("Acesso negado: somente administradores podem gerenciar funcionários");
        }
        return usuarioLogado;
    }
}
