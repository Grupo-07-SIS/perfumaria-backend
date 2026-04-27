package com.perfumaria.service;

import com.perfumaria.config.GerenciadorTokenJwt;
import com.perfumaria.dto.auth.AuthTokenResponseDTO;
import com.perfumaria.dto.auth.LoginRequestDTO;
import com.perfumaria.dto.auth.UsuarioResumoDTO;
import com.perfumaria.exception.IncorrectLoginException;
import com.perfumaria.mapper.AuthMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @Value("${jwt.validity}")
    private long jwtValidity;

    public AuthTokenResponseDTO login(LoginRequestDTO request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
            );
        } catch (BadCredentialsException e) {
            throw new IncorrectLoginException("Usuário ou senha inválidos");
        }

        UsuarioResumoDTO usuarioResumo = (UsuarioResumoDTO) authentication.getPrincipal();

        String token = gerenciadorTokenJwt.generateToken(authentication);

        return AuthMapper.toAuthTokenResponseDTO(usuarioResumo, token, jwtValidity);
    }
}
