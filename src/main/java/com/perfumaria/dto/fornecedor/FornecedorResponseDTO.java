package com.perfumaria.dto.fornecedor;

import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Fornecedor retornado pela API")
public class FornecedorResponseDTO {

    @Schema(description = "ID do fornecedor", example = "1")
    private Long id;

    @Schema(description = "Nome do fornecedor", example = "Natura Cosméticos")
    private String nome;

    @Schema(description = "CNPJ do fornecedor", example = "12345678000195")
    private String cnpj;

    @Schema(description = "Telefone do fornecedor", example = "11987654321")
    private String telefone;

    @Schema(description = "Email do fornecedor", example = "contato@natura.com")
    private String email;

    @Schema(description = "ID da organização", example = "1")
    private Long fkOrganizacao;

    @Schema(description = "Nome da organização", example = "Perfumaria Central")
    private String organizacaoNome;

    @Schema(description = "Endereço do fornecedor")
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

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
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
