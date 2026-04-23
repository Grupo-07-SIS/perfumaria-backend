package com.perfumaria.dto.fornecedor;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro ou atualização de fornecedor")
public class FornecedorRequestDTO {

    @Schema(description = "Nome do fornecedor", example = "Natura Cosméticos")
    private String nome;

    @Schema(description = "Telefone do fornecedor", example = "11987654321")
    private String numero;

    @Schema(description = "Email do fornecedor", example = "contato@natura.com")
    private String email;

    @Schema(description = "ID da organização vinculada", example = "1")
    private Long fkOrganizacao;

    @Schema(description = "Endereço do fornecedor")
    private EnderecoRequestDTO endereco;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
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

    public EnderecoRequestDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoRequestDTO endereco) {
        this.endereco = endereco;
    }
}
