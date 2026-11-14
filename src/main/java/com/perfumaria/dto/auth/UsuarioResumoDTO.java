package com.perfumaria.dto.auth;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumo do usuário autenticado")
public class UsuarioResumoDTO implements UserDetails {

    @Schema(description = "ID do usuário", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Nome do usuário", example = "João Silva")
    private String nome;

    @Schema(description = "Email do usuário", example = "joao@email.com")
    private String email;

    @Schema(description = "Tipo/função do usuário", example = "ADMIN")
    private String tipoUsuario;

    @JsonIgnore
    private boolean enabled;

    @Schema(description = "ID da organização do usuário autenticado", example = "1", nullable = true)
    private Long idOrganizacao;

    @Schema(description = "Indica se o usuario e dono da organizacao")
    private boolean donoOrganizacao;

    @JsonIgnore
    @Schema(hidden = true)
    private String senha;
    @JsonIgnore
    private Integer status = 1;
    @JsonIgnore
    private int versaoAutenticacao;

    @JsonIgnore
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; this.enabled = Integer.valueOf(1).equals(status); }
    @JsonIgnore
    public int getVersaoAutenticacao() { return versaoAutenticacao; }
    public void setVersaoAutenticacao(int versao) { this.versaoAutenticacao = versao; }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public Long getIdOrganizacao() {
        return idOrganizacao;
    }

    public void setIdOrganizacao(Long idOrganizacao) {
        this.idOrganizacao = idOrganizacao;
    }

    public boolean isDonoOrganizacao() { return donoOrganizacao; }

    public void setDonoOrganizacao(boolean donoOrganizacao) { this.donoOrganizacao = donoOrganizacao; }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @JsonIgnore
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + tipoUsuario.toUpperCase()));
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return senha;
    }

    @JsonIgnore
    @Override
    public String getUsername() {
        return email;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
