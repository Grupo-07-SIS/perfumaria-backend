package com.perfumaria.dto.endereco;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro ou atualização de endereço")
public class EnderecoRequestDTO {

    @Schema(description = "Nome da rua", example = "Rua das Flores")
    private String rua;

    @Schema(description = "Número do endereço", example = "123")
    private String numero;

    @Schema(description = "Complemento", example = "Apto 42")
    private String complemento;

    @Schema(description = "CEP do endereço", example = "01234-567")
    private String cep;

    @Schema(description = "Bairro", example = "Centro")
    private String bairro;

    @Schema(description = "Cidade", example = "São Paulo")
    private String cidade;

    @Schema(description = "UF", example = "SP")
    private String uf;

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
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
