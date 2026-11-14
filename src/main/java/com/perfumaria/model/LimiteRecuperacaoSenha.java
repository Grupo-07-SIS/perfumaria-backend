package com.perfumaria.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/** Persistência compartilhada; acesso atômico pelo RateLimitService via JDBC na mesma transação JPA. */
@Entity @IdClass(LimiteRecuperacaoSenha.Chave.class)
public class LimiteRecuperacaoSenha {
    @Id private String chaveHash;
    @Id private String escopo;
    private Instant inicioJanela;
    private Instant expiraEm;
    private int contador;
    private Instant bloqueadoAte;
    public Instant getInicioJanela() { return inicioJanela; }
    public Instant getExpiraEm() { return expiraEm; }
    public int getContador() { return contador; }
    public Instant getBloqueadoAte() { return bloqueadoAte; }
    public static class Chave implements Serializable {
        public String chaveHash;
        public String escopo;
        public Chave() { }
        @Override public boolean equals(Object obj) {
            return obj instanceof Chave c && Objects.equals(chaveHash, c.chaveHash) && Objects.equals(escopo, c.escopo);
        }
        @Override public int hashCode() { return Objects.hash(chaveHash, escopo); }
    }
}