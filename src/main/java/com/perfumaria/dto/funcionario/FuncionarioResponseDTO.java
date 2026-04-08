package com.perfumaria.dto.funcionario;

import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Funcionário retornado pela API")
public class FuncionarioResponseDTO {

    @Schema(description = "ID do funcionário", example = "1")
    private Long id;

    @Schema(description = "Nome do funcionário", example = "Carlos Souza")
    private String nome;

    @Schema(description = "Email do funcionário", example = "carlos@perfumaria.com")
    private String email;

    @Schema(description = "Status (1=ativo, 0=inativo)", example = "1")
    private Integer status;

    @Schema(description = "ID do tipo de usuário", example = "1")
    private Long fkTipoUsuario;

    @Schema(description = "Nome da função do usuário", example = "Vendedor")
    private String tipoUsuarioNome;

    @Schema(description = "ID da organização", example = "1")
    private Long fkOrganizacao;

    @Schema(description = "Nome da organização", example = "Perfumaria Central")
    private String organizacaoNome;

    @Schema(description = "Endereço do funcionário")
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getFkTipoUsuario() {
        return fkTipoUsuario;
    }

    public void setFkTipoUsuario(Long fkTipoUsuario) {
        this.fkTipoUsuario = fkTipoUsuario;
    }

    public String getTipoUsuarioNome() {
        return tipoUsuarioNome;
    }

    public void setTipoUsuarioNome(String tipoUsuarioNome) {
        this.tipoUsuarioNome = tipoUsuarioNome;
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
