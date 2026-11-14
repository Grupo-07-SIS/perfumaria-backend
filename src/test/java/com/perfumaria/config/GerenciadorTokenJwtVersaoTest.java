package com.perfumaria.config;

import com.perfumaria.dto.auth.UsuarioResumoDTO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class GerenciadorTokenJwtVersaoTest {
    private final byte[] secret = new byte[32]; // Chave somente fixture de teste.
    private GerenciadorTokenJwt manager() {
        var jwt = new GerenciadorTokenJwt();
        ReflectionTestUtils.setField(jwt, "secret", Base64.getEncoder().encodeToString(secret));
        ReflectionTestUtils.setField(jwt, "jwtTokenValidity", 3600L); return jwt;
    }
    private UsuarioResumoDTO usuario() {
        var user = new UsuarioResumoDTO(); user.setEmail("teste@teste.com"); user.setTipoUsuario("Admin"); user.setStatus(1); return user;
    }
    @Test
    void legadoSomenteVersaoZeroEContaAtiva() {
        var user = usuario(); var jwt = manager();
        String legado = Jwts.builder().subject(user.getUsername()).expiration(new Date(System.currentTimeMillis() + 60000))
            .signWith(Keys.hmacShaKeyFor(secret)).compact();
        assertTrue(jwt.validateToken(legado, user));
        user.setVersaoAutenticacao(1); assertFalse(jwt.validateToken(legado, user));
        user.setVersaoAutenticacao(0); user.setStatus(0); assertFalse(jwt.validateToken(legado, user));
    }
    @Test
    void claimNovaVersaoRevogaAnteriorESemVazamentoNoDto() {
        var user = usuario(); var jwt = manager();
        String anterior = jwt.generateToken(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        assertTrue(jwt.validateToken(anterior, user));
        user.setVersaoAutenticacao(1); assertFalse(jwt.validateToken(anterior, user));
        String novo = jwt.generateToken(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        assertTrue(jwt.validateToken(novo, user));
        user.setStatus(0); assertFalse(jwt.validateToken(novo, user));
    }
}