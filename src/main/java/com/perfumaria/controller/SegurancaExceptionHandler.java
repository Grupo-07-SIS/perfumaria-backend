package com.perfumaria.controller;

import com.perfumaria.config.SegurancaErrorResponse;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.exception.SegurancaException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice(assignableTypes = {PerguntasSegurancaController.class, RecuperacaoSenhaController.class, CsrfController.class})
public class SegurancaExceptionHandler {
    @ExceptionHandler(SegurancaException.class)
    public ResponseEntity<ErrorResponseDTO> dominio(SegurancaException e, HttpServletRequest request) {
        var builder = ResponseEntity.status(e.getStatus()).cacheControl(CacheControl.noStore());
        if (e.getStatus() == 429) builder.header("Retry-After", Long.toString(e.getRetryAfter()));
        return builder.body(SegurancaErrorResponse.body(e.getStatus(), e.getMessage(), request.getRequestURI()));
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponseDTO> dados(Exception e, HttpServletRequest request) {
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore())
            .body(SegurancaErrorResponse.body(400, "Dados de segurança inválidos.", request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> inesperado(Exception e, HttpServletRequest request) {
        // Não registrar exceção/stacktrace: mensagens SQL podem conter hashes ou valores de campos.
        org.slf4j.LoggerFactory.getLogger(SegurancaExceptionHandler.class).error("[SEGURANCA_CONTA] Falha interna sem detalhes sensíveis");
        return ResponseEntity.internalServerError().cacheControl(CacheControl.noStore())
            .body(SegurancaErrorResponse.body(500, "Não foi possível concluir a operação.", request.getRequestURI()));
    }
}