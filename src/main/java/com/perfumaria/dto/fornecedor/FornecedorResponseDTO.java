package com.perfumaria.dto.fornecedor;

import com.perfumaria.dto.endereco.EnderecoResponseDTO;

public class FornecedorResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private Long fkOrganizacao;
    private String organizacaoNome;
    private EnderecoResponseDTO endereco;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public Long getFkOrganizacao() {
        return fkOrganizacao;
    }

    public void setFkOrganizacao(Long fkOrganizacao) {
        this.fkOrganizacao = fkOrganizacao;
    }

    public String getOrganizacaoNome() {
        return organizacaoNome;
    }

    public void setOrganizacaoNome(String organizacaoNome) {
        this.organizacaoNome = organizacaoNome;
    }

    public EnderecoResponseDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoResponseDTO endereco) {
        this.endereco = endereco;
    }
}
