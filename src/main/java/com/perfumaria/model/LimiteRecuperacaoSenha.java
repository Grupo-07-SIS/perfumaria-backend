package com.perfumaria.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/** Persistência compartilhada; acesso atômico pelo RateLimitService via JDBC na mesma transação JPA. */
@Entity @IdClass(LimiteRecuperacaoSenha.Chave.class)
public class LimiteRecuperacaoSenha {
    @Id @Column(length = 64, columnDefinition = "CHAR(64)") private String chaveHash;
    @Id @Column(length = 32) private String escopo;
    @Column(nullable = false) @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.TIMESTAMP) private Instant inicioJanela;
    @Column(nullable = false) @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.TIMESTAMP) private Instant expiraEm;
    @Column(nullable = false) @org.hibernate.annotations.ColumnDefault("0") private int contador;
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.TIMESTAMP) private Instant bloqueadoAte;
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