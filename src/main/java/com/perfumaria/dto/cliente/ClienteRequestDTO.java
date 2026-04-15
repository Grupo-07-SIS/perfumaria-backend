package com.perfumaria.dto.cliente;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro ou atualização de cliente")
public class ClienteRequestDTO {

    @Schema(description = "Nome completo do cliente", example = "Maria Silva")
    private String nome;

    @Schema(description = "Telefone do cliente", example = "11999998888")
    private String telefone;

    @Schema(description = "Endereço do cliente")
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

    public EnderecoRequestDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoRequestDTO endereco) {
        this.endereco = endereco;
    }
}
