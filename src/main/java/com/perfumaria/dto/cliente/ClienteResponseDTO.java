package com.perfumaria.dto.cliente;

import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cliente retornado pela API")
public class ClienteResponseDTO {

    @Schema(description = "ID do cliente", example = "1")
    private Long id;

    @Schema(description = "Nome completo do cliente", example = "Maria Silva")
    private String nome;

    @Schema(description = "Gênero do cliente", example = "Feminino")
    private String genero;

    @Schema(description = "Telefone do cliente", example = "11999998888")
    private String telefone;

    @Schema(description = "Status do cliente (1=ativo, 0=inativo)", example = "1")
    private Integer status;

    @Schema(description = "Data de cadastro", example = "2026-01-15")
    private String dataCadastro;

    @Schema(description = "Endereço do cliente")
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

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(String dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public EnderecoResponseDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoResponseDTO endereco) {
        this.endereco = endereco;
    }
}
