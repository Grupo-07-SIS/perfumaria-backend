package com.perfumaria.service;

import com.perfumaria.config.GerenciadorTokenJwt;
import com.perfumaria.dto.auth.AuthTokenResponseDTO;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.auth.UsuarioResumoDTO;
import com.perfumaria.exception.IncorrectLoginException;
import com.perfumaria.mapper.AuthMapper;
import com.perfumaria.model.Usuario;
import com.perfumaria.repository.AuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private AuthRepository authRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @Value("${jwt.validity}")
    private long jwtValidity;

    public AuthTokenResponseDTO login(LoginRequestDTO request) {
        Optional<Usuario> usuario = authRepository.findByEmail(request.getEmail());

        if (usuario.isEmpty()) {
            throw new IncorrectLoginException("O Email está incorreto");
        }

        UsuarioResumoDTO usuarioResumo = AuthMapper.toUsuarioResumoDTO(usuario.get());

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usuarioResumo.getEmail(), request.getSenha())
            );
        } catch (BadCredentialsException e) {
            throw new IncorrectLoginException("Senha incorreta");
        }

        // String token = gerenciadorTokenJwt.generateToken(authentication);

        return AuthMapper.toAuthTokenResponseDTO(usuarioResumo, token, jwtValidity);
    }
}
