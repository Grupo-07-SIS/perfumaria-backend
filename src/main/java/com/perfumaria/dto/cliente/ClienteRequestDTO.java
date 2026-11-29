package com.perfumaria.dto.cliente;

import java.util.Locale;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

@Schema(description = "Dados para cadastro de cliente")
public class ClienteRequestDTO {

    @NotBlank(message = "nome é obrigatório")
    @Size(max = 45, message = "nome deve ter no máximo 45 caracteres")
    @Schema(description = "Nome completo do cliente", example = "Maria Silva")
    private String nome;

    @NotBlank(message = "cpf é obrigatório")
    @Pattern(regexp = "(?!([0-9])\\1{10})[0-9]{11}", message = "cpf deve conter 11 dígitos válidos")
    @CPF(message = "cpf inválido")
    @Schema(description = "CPF do cliente", example = "52998224725")
    private String cpf;

    @NotBlank(message = "telefone é obrigatório")
    @Size(max = 11, message = "telefone deve ter no máximo 11 caracteres")
    @Pattern(regexp = "\\d{10,11}", message = "telefone deve conter DDD e 10 ou 11 dígitos")
    @Schema(description = "Telefone do cliente", example = "11999998888")
    private String telefone;

    @NotBlank(message = "email é obrigatório")
    @Email(message = "email deve ser válido")
    @Size(max = 100, message = "email deve ter no máximo 100 caracteres")
    @Schema(description = "Email do cliente", example = "maria@email.com")
    private String email;

    @Valid
    @Schema(description = "Endereco do cliente")
    private EnderecoRequestDTO endereco;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf == null ? null : cpf.replaceAll("[\\s.-]", "");
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone == null ? null : telefone.replaceAll("[\\s().-]", "");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public EnderecoRequestDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoRequestDTO endereco) {
        this.endereco = endereco;
    }
}
