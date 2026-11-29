package com.perfumaria.dto.cliente;

import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Cliente retornado pela API")
public class ClienteResponseDTO {

    @Schema(description = "ID do cliente", example = "1")
    private Long id;

    @Schema(description = "Nome completo do cliente", example = "Maria Silva")
    private String nome;

    @Schema(description = "CPF do cliente; nulo para cadastros anteriores")
    private String cpf;

    @Schema(description = "Total de pedidos do cliente", example = "15")
    private Integer totalPedidos;

    @Schema(description = "Telefone do cliente", example = "11999998888")
    private String telefone;

    @Schema(description = "Email do cliente", example = "maria@email.com")
    private String email;

    @Schema(description = "Data de cadastro", example = "2026-01-15")
    private LocalDate dataCadastro;

    @Schema(description = "Status do cliente", example = "1")
    private Integer status;

    @Schema(description = "Endereco do cliente")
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

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public Integer getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(Integer totalPedidos) {
        this.totalPedidos = totalPedidos;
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

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public EnderecoResponseDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoResponseDTO endereco) {
        this.endereco = endereco;
    }
}
