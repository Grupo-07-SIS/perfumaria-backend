package com.perfumaria.exception;

/** Apenas erros esperados de domínio; nunca encapsular falhas de persistência nesta exceção. */
public class SegurancaException extends RuntimeException {
    private final int status;
    private final long retryAfter;
    public SegurancaException(int status, String message) { this(status, message, 0); }
    public SegurancaException(int status, String message, long retryAfter) {
        super(message); this.status = status; this.retryAfter = retryAfter;
    }
    public int getStatus() { return status; }
    public long getRetryAfter() { return retryAfter; }
    public static SegurancaException invalido() { return new SegurancaException(401, "Credenciais ou autorização de recuperação inválidas."); }
    public static SegurancaException dados() { return new SegurancaException(400, "Dados de segurança inválidos."); }
}