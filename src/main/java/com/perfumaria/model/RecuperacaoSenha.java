package com.perfumaria.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class RecuperacaoSenha {
    public enum Fase { PERGUNTAS, REDEFINICAO, CONSUMIDA, REVOGADA }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRecuperacao;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fkUsuario", nullable = false)
    @JsonIgnore private Usuario usuario;
    @JsonIgnore @Column(nullable = false, unique = true, length = 64, columnDefinition = "CHAR(64)") private String tokenDesafioHash;
    @JsonIgnore @Column(unique = true, length = 64, columnDefinition = "CHAR(64)") private String tokenRedefinicaoHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24, columnDefinition = "VARCHAR(24)") private Fase fase;
    @Column(nullable = false) @org.hibernate.annotations.ColumnDefault("0")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.SMALLINT) private int tentativas;
    @Column(nullable = false) private Instant criadoEm;
    @Column(nullable = false) private Instant expiraEm;
    private Instant consumidoEm;

    protected RecuperacaoSenha() { }
    public RecuperacaoSenha(Usuario usuario, String hash, Instant agora, Instant expira) {
        this.usuario = usuario; this.tokenDesafioHash = hash; this.fase = Fase.PERGUNTAS;
        this.criadoEm = agora; this.expiraEm = expira;
    }
    public Long getIdRecuperacao() { return idRecuperacao; }
    @JsonIgnore public Usuario getUsuario() { return usuario; }
    public Fase getFase() { return fase; }
    public Instant getExpiraEm() { return expiraEm; }
    public int getTentativas() { return tentativas; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getConsumidoEm() { return consumidoEm; }
    public void falhou() { if (++tentativas >= 5) fase = Fase.REVOGADA; }
    public void autorizar(String hash, Instant expira) { tokenRedefinicaoHash = hash; expiraEm = expira; fase = Fase.REDEFINICAO; }
    public void consumir(Instant agora) { fase = Fase.CONSUMIDA; consumidoEm = agora; }
    public void revogar() { if (fase != Fase.CONSUMIDA) fase = Fase.REVOGADA; }
}