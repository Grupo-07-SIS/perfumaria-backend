package com.perfumaria.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfumaria.dto.error.ErrorResponseDTO;
import jakarta.servlet.http.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.time.Instant;

@Component
public class SegurancaErrorResponse {
    private final ObjectMapper mapper;
    public SegurancaErrorResponse(ObjectMapper mapper) { this.mapper = mapper; }
    public static ErrorResponseDTO body(int status, String message, String path) {
        ErrorResponseDTO dto = new ErrorResponseDTO();
        dto.setTimestamp(Instant.now().toString()); dto.setStatus(status);
        dto.setError(HttpStatus.valueOf(status).getReasonPhrase()); dto.setMessage(message); dto.setPath(path);
        return dto;
    }
    public void write(HttpServletRequest request, HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status); response.setContentType("application/json"); response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        mapper.writeValue(response.getWriter(), body(status, message, request.getRequestURI()));
    }
}