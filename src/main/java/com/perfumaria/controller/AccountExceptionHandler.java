package com.perfumaria.controller;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice(assignableTypes = {AuthController.class, ClientesController.class,
        FornecedoresController.class, FuncionariosController.class})
public class AccountExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(AccountExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ErrorResponseDTO body = error(HttpStatus.BAD_REQUEST, "Confira os dados informados.",
                request.getDescription(false).replaceFirst("^uri=", ""));
        body.setFields(fields);
        return new ResponseEntity<>(body, headers, status);
    }

    @ExceptionHandler({EmailDuplicadoException.class, TelefoneDuplicadoException.class})
    public ResponseEntity<ErrorResponseDTO> duplicate(RuntimeException exception, HttpServletRequest request) {
        boolean email = exception instanceof EmailDuplicadoException;
        ErrorResponseDTO body = error(HttpStatus.CONFLICT,
                email ? "Este e-mail já está cadastrado." : "Este telefone já está cadastrado.", request.getRequestURI());
        body.setFields(Map.of(email ? "email" : "telefone", body.getMessage()));
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<ErrorResponseDTO> invalid(DadosInvalidosException exception, HttpServletRequest request) {
        return ResponseEntity.badRequest().body(error(HttpStatus.BAD_REQUEST, exception.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler({IncorrectLoginException.class, SenhaAtualInvalidaException.class})
    public ResponseEntity<ErrorResponseDTO> unauthorized(RuntimeException exception, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error(HttpStatus.UNAUTHORIZED,
                exception instanceof SenhaAtualInvalidaException ? "Senha atual incorreta." : "E-mail ou senha incorretos.", request.getRequestURI()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponseDTO> notFound(RecursoNaoEncontradoException exception, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(HttpStatus.NOT_FOUND,
                "O registro não foi encontrado.", request.getRequestURI()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> forbidden(AccessDeniedException exception, HttpServletRequest request) {
        if (request.getUserPrincipal() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error(HttpStatus.UNAUTHORIZED,
                    "Entre novamente para continuar.", request.getRequestURI()));
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error(HttpStatus.FORBIDDEN,
                "Você não tem permissão para realizar esta operação.", request.getRequestURI()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> integrity(DataIntegrityViolationException exception, HttpServletRequest request) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof java.sql.SQLException sql
                    && ("23505".equals(sql.getSQLState()) || sql.getErrorCode() == 1062)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error(HttpStatus.CONFLICT,
                        "Já existe um cadastro com esses dados. Confira e-mail e telefone.", request.getRequestURI()));
            }
            cause = cause.getCause();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error(HttpStatus.CONFLICT,
                "Não foi possível concluir a operação por um conflito com os dados cadastrados.", request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> unexpected(Exception exception, HttpServletRequest request) {
        LOG.error("Falha interna em {}", request.getRequestURI(), exception);
        return ResponseEntity.internalServerError().body(error(HttpStatus.INTERNAL_SERVER_ERROR,
                "O servidor está temporariamente indisponível. Tente novamente em instantes.", request.getRequestURI()));
    }

    private ErrorResponseDTO error(HttpStatus status, String message, String path) {
        ErrorResponseDTO body = new ErrorResponseDTO();
        body.setTimestamp(Instant.now().toString());
        body.setStatus(status.value());
        body.setError(status.getReasonPhrase());
        body.setMessage(message);
        body.setPath(path);
        return body;
    }
}