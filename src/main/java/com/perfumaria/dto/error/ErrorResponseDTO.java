package com.perfumaria.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta padrao de erro")
public class ErrorResponseDTO {

    private java.util.Map<String, String> fields;

    public java.util.Map<String, String> getFields() {
        return fields;
    }

    public void setFields(java.util.Map<String, String> fields) {
        this.fields = fields;
    }

    @Schema(description = "Data e hora do erro", example = "2026-04-08T10:30:00")
    private String timestamp;

    @Schema(description = "Código HTTP do erro", example = "404")
    private Integer status;

    @Schema(description = "Tipo do erro", example = "Not Found")
    private String error;

    @Schema(description = "Mensagem detalhada do erro", example = "Recurso não encontrado")
    private String message;

    @Schema(description = "Caminho da requisição", example = "/clientes/99")
    private String path;

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
