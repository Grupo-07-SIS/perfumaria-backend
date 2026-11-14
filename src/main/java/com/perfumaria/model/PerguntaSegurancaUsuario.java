package com.perfumaria.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class PerguntaSegurancaUsuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPerguntaSeguranca;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "fkUsuario", nullable = false)
    @JsonIgnore private Usuario usuario;
    @Column(nullable = false) @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.SMALLINT)
    private int ordem;
    @Column(nullable = false, length = 255) private String pergunta;
    @JsonIgnore @Column(nullable = false, length = 255) private String respostaHash;
    @Column(nullable = false) private Instant criadoEm;
    @Column(nullable = false) private Instant atualizadoEm;

    protected PerguntaSegurancaUsuario() { }
    public PerguntaSegurancaUsuario(Usuario usuario, int ordem, String pergunta, String hash, Instant agora) {
        this.usuario = usuario; this.ordem = ordem; this.pergunta = pergunta;
        this.respostaHash = hash; this.criadoEm = agora; this.atualizadoEm = agora;
    }
    public Long getIdPerguntaSeguranca() { return idPerguntaSeguranca; }
    public int getOrdem() { return ordem; }
    public String getPergunta() { return pergunta; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
    @JsonIgnore public String getRespostaHash() { return respostaHash; }
}