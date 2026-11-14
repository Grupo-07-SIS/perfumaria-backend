package com.perfumaria.service;

import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Component;

/** V1 = HMAC-SHA256, salt 16 bytes, 310000 iterações, derivação 256 bits. Não usa BCrypt. */
@Component
public class RespostaSegurancaHasher {
    private static final String PREFIX = "{pbkdf2-sha256-v1}";
    private final Pbkdf2PasswordEncoder encoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    public String hash(String resposta) { return PREFIX + encoder.encode(resposta); }
    public boolean matches(String resposta, String hash) {
        return hash != null && hash.startsWith(PREFIX) && encoder.matches(resposta, hash.substring(PREFIX.length()));
    }
}