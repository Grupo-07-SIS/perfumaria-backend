package com.perfumaria.dto.fornecedor;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Locale;

@Schema(description = "Dados para cadastro ou atualização de fornecedor")
public class FornecedorRequestDTO {

    @NotBlank(message = "nome é obrigatório")
    @Size(max = 45, message = "nome deve ter no máximo 45 caracteres")
    @Schema(description = "Nome do fornecedor", example = "Natura Cosméticos")
    private String nome;

    @NotBlank(message = "cnpj é obrigatório")
    @Pattern(regexp = "\\d{14}", message = "cnpj deve conter 14 dígitos")
    @Schema(description = "CNPJ do fornecedor, somente dígitos", example = "12345678000195")
    private String cnpj;

    @Size(max = 45, message = "telefone deve ter no máximo 45 caracteres")
    @Pattern(regexp = "\\d{10,11}", message = "telefone deve conter DDD e 10 ou 11 dígitos")
    @Schema(description = "Telefone do fornecedor", example = "11987654321")
    private String telefone;

    @Email(message = "email com formato inválido")
    @Size(max = 45, message = "email deve ter no máximo 45 caracteres")
    @Schema(description = "Email do fornecedor", example = "contato@natura.com")
    private String email;

    @Schema(description = "ID da organização vinculada", example = "1")
    private Long fkOrganizacao;

    @Valid
    @Schema(description = "Endereço do fornecedor")
    private EnderecoRequestDTO endereco;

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
        this.telefone = telefone == null || telefone.isBlank() ? null : telefone.replaceAll("[\\s().-]", "");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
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
