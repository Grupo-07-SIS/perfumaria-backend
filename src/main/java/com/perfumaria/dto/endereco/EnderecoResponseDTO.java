package com.perfumaria.dto.endereco;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Endereço retornado pela API")
public class EnderecoResponseDTO extends EnderecoRequestDTO {

    @Schema(description = "ID do endereço", example = "1")
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
