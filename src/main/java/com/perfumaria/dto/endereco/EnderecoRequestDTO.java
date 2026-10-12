package com.perfumaria.dto.endereco;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro ou atualizacao de endereco")
public class EnderecoRequestDTO {

    @Schema(description = "Logradouro", example = "Rua das Flores")
    @Size(max = 45)
    private String logradouro;

    @Schema(description = "Numero do endereco", example = "123")
    @Size(max = 45)
    private String numero;

    @Schema(description = "Complemento", example = "Apto 42")
    @Size(max = 45)
    private String complemento;

    @Schema(description = "CEP do endereco", example = "01234-567")
    @Size(max = 45)
    private String cep;

    @Schema(description = "Bairro", example = "Centro")
    @Size(max = 45)
    private String bairro;

    @Schema(description = "Cidade", example = "Sao Paulo")
    @Size(max = 45)
    private String cidade;

    @Schema(description = "UF", example = "SP")
    @Size(max = 45)
    private String uf;

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }
}
