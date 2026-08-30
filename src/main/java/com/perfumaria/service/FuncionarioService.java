package com.perfumaria.service;

import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioResponseDTO;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.mapper.FuncionarioMapper;
import com.perfumaria.model.Organizacao;
import com.perfumaria.model.TipoUsuario;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.FuncionarioRepository;
import com.perfumaria.repository.OrganizacaoRepository;
import com.perfumaria.repository.TipoUsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class FuncionarioService {

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;

    @Autowired
    private OrganizacaoRepository organizacaoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<FuncionarioResponseDTO> listar(String nome) {
        List<Usuario> funcionarios = nome == null || nome.isBlank()
                ? funcionarioRepository.findAllByTipoUsuarioIsNotNull()
                : funcionarioRepository.findAllByTipoUsuarioIsNotNullAndNomeContainingIgnoreCase(nome.trim());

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

        Organizacao organizacao = organizacaoRepository.findById(request.getFkOrganizacao())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Organização não encontrada"));

        String senhaCriptografada = passwordEncoder.encode(request.getSenha());

        Usuario usuario = FuncionarioMapper.toEntity(request, tipoUsuario, organizacao, senhaCriptografada);
        Usuario salvo = funcionarioRepository.save(usuario);

        return FuncionarioMapper.toResponseDTO(salvo);
    }

    public FuncionarioResponseDTO atualizar(UUID id, FuncionarioRequestDTO request) {
        Usuario usuario = funcionarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário não encontrado"));

        if (!usuario.getEmail().equals(request.getEmail())
                && funcionarioRepository.existsByEmail(request.getEmail())) {
            throw new EmailDuplicadoException("Email já cadastrado");
        }

        TipoUsuario tipoUsuario = tipoUsuarioRepository.findById(request.getFkTipoUsuario())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de usuário não encontrado"));

        Organizacao organizacao = organizacaoRepository.findById(request.getFkOrganizacao())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Organização não encontrada"));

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
        funcionarioRepository.deleteById(id);
    }
}
