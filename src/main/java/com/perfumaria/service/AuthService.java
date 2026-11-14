package com.perfumaria.service;

import com.perfumaria.config.GerenciadorTokenJwt;
import com.perfumaria.dto.auth.AlterarEmailRequestDTO;
import com.perfumaria.dto.auth.AlterarSenhaRequestDTO;
import com.perfumaria.dto.auth.AuthTokenResponseDTO;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.auth.UsuarioResumoDTO;
import com.perfumaria.exception.DadosInvalidosException;
import com.perfumaria.exception.EmailDuplicadoException;
import com.perfumaria.exception.IncorrectLoginException;
import com.perfumaria.exception.RecursoNaoEncontradoException;
import com.perfumaria.exception.SenhaAtualInvalidaException;
import com.perfumaria.mapper.AuthMapper;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private com.perfumaria.repository.RecuperacaoSenhaRepository recuperacoes;

    @Value("${jwt.validity}")
    private long jwtValidity;

    public AuthTokenResponseDTO login(LoginRequestDTO request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
            );
        } catch (AuthenticationException e) {
            throw new IncorrectLoginException("Usuário ou senha inválidos");
        }

        UsuarioResumoDTO usuarioResumo = (UsuarioResumoDTO) authentication.getPrincipal();

        String token = gerenciadorTokenJwt.generateToken(authentication);

        return AuthMapper.toAuthTokenResponseDTO(usuarioResumo, token, jwtValidity);
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public AuthTokenResponseDTO alterarSenha(String emailAutenticado, AlterarSenhaRequestDTO request) {
        Usuario usuario = buscarUsuarioAutenticado(emailAutenticado);
        validarSenhaAtual(usuario, request.getSenhaAtual());
        if (passwordEncoder.matches(request.getNovaSenha(), usuario.getSenha())) {
            throw new DadosInvalidosException("A nova senha deve ser diferente da senha atual");
        }

        usuario.setSenha(passwordEncoder.encode(request.getNovaSenha()));
        usuario.setVersaoAutenticacao(Math.incrementExact(usuario.getVersaoAutenticacao()));
        recuperacoes.findByUsuarioIdUsuario(usuario.getIdUsuario()).forEach(com.perfumaria.model.RecuperacaoSenha::revogar);
        usuarioRepository.save(usuario);
        return criarNovaSessao(usuario);
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public AuthTokenResponseDTO alterarEmail(String emailAutenticado, AlterarEmailRequestDTO request) {
        Usuario usuario = buscarUsuarioAutenticado(emailAutenticado);
        validarSenhaAtual(usuario, request.getSenhaAtual());

        String novoEmail = request.getNovoEmail().trim().toLowerCase(Locale.ROOT);
        if (novoEmail.equalsIgnoreCase(usuario.getEmail())) {
            throw new DadosInvalidosException("O novo e-mail deve ser diferente do e-mail atual");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(novoEmail)) {
            throw new EmailDuplicadoException("Este e-mail já está cadastrado");
        }

        usuario.setEmail(novoEmail);
        usuario.setVersaoAutenticacao(Math.incrementExact(usuario.getVersaoAutenticacao()));
        recuperacoes.findByUsuarioIdUsuario(usuario.getIdUsuario()).forEach(com.perfumaria.model.RecuperacaoSenha::revogar);
        Usuario salvo = usuarioRepository.save(usuario);
        return criarNovaSessao(salvo);
    }

    private Usuario buscarUsuarioAutenticado(String email) {
        if (email == null || email.isBlank()) {
            throw new IncorrectLoginException("Usuário não autenticado");
        }
        return usuarioRepository.idByEmail(email).flatMap(usuarioRepository::lockById)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta autenticada não encontrada"));
    }

    private void validarSenhaAtual(Usuario usuario, String senhaAtual) {
        if (senhaAtual == null || !passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new SenhaAtualInvalidaException();
        }
    }

    private AuthTokenResponseDTO criarNovaSessao(Usuario usuario) {
        UsuarioResumoDTO usuarioResumo = AuthMapper.toUsuarioResumoDTO(usuario);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                usuarioResumo,
                null,
                usuarioResumo.getAuthorities());
        String token = gerenciadorTokenJwt.generateToken(authentication);
        return AuthMapper.toAuthTokenResponseDTO(usuarioResumo, token, jwtValidity);
    }
}
