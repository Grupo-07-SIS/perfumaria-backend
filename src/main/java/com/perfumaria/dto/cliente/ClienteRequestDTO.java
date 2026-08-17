package com.perfumaria.dto.cliente;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de cliente")
public class ClienteRequestDTO {

    @NotBlank(message = "nome é obrigatório")
    @Size(max = 45, message = "nome deve ter no máximo 45 caracteres")
    @Schema(description = "Nome completo do cliente", example = "Maria Silva")
    private String nome;

    @Size(max = 20, message = "telefone deve ter no máximo 20 caracteres")
    @Schema(description = "Telefone do cliente", example = "11999998888")
    private String telefone;

    @NotBlank(message = "email é obrigatório")
    @Email(message = "email deve ser válido")
    @Size(max = 120, message = "email deve ter no máximo 120 caracteres")
    @Schema(description = "Email do cliente", example = "cliente@email.com")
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

    public EnderecoRequestDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoRequestDTO endereco) {
        this.endereco = endereco;
    }
}
