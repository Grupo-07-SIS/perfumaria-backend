package com.perfumaria.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT, reason = "Telefone já cadastrado")
public class TelefoneDuplicadoException extends RuntimeException {
    public TelefoneDuplicadoException(String message) {
        super(message);
    }
}
