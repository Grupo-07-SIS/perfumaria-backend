package com.perfumaria.controller;

import com.perfumaria.dto.endereco.EnderecoRequestDTO;
import com.perfumaria.dto.endereco.EnderecoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enderecos")
@Tag(name = "Enderecos")
public class EnderecosController {

    @GetMapping
    @Operation(summary = "Listar enderecos do usuario")
    @ApiResponse(responseCode = "200", description = "Lista de enderecos", content = @Content(array = @ArraySchema(schema = @Schema(implementation = EnderecoResponseDTO.class))))
    public ResponseEntity<List<EnderecoResponseDTO>> listar() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo endereco")
    @ApiResponse(responseCode = "201", description = "Endereco criado", content = @Content(schema = @Schema(implementation = EnderecoResponseDTO.class)))
    public ResponseEntity<EnderecoResponseDTO> criar(@RequestBody EnderecoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar endereco")
    @ApiResponse(responseCode = "200", description = "Endereco atualizado", content = @Content(schema = @Schema(implementation = EnderecoResponseDTO.class)))
    public ResponseEntity<EnderecoResponseDTO> atualizar(@PathVariable Long id, @RequestBody EnderecoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover endereco")
    @ApiResponse(responseCode = "204", description = "Endereco removido")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
