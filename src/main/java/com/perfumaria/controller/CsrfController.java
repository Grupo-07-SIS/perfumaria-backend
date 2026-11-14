package com.perfumaria.controller;

import org.springframework.http.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
public class CsrfController {
    public record CsrfResponse(String token, String headerName) {
        @Override public String toString() { return "CsrfResponse[REDACTED]"; }
    }
    @GetMapping("/auth/csrf")
    @io.swagger.v3.oas.annotations.security.SecurityRequirements
    public ResponseEntity<CsrfResponse> csrf(CsrfToken token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new CsrfResponse(token.getToken(), token.getHeaderName()));
    }
}