package com.perfumaria.service;

import com.perfumaria.exception.SegurancaException;
import org.springframework.stereotype.Component;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class TokenRecuperacaoService {
    private final SecureRandom random = new SecureRandom();
    public String gerar() {
        byte[] bytes = new byte[32]; random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    public String hash(String token) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) throw SegurancaException.invalido();
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 indisponível", e); }
    }
}