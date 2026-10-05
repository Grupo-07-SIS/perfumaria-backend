package com.perfumaria.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.funcionario.FuncionarioRequestDTO;
import com.perfumaria.dto.funcionario.FuncionarioResponseDTO;
import com.perfumaria.service.FuncionarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/funcionarios")
@Tag(name = "Funcionários")
public class FuncionariosController {

    @Autowired
    private FuncionarioService funcionarioService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
        @Operation(summary = "Listar funcionarios", description = "Retorna os funcionarios cadastrados e permite busca parcial por nome.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de funcionarios retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = FuncionarioResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        public ResponseEntity<List<FuncionarioResponseDTO>> listar(
                        @RequestParam(required = false)
                        @Parameter(description = "Nome do funcionario para busca parcial", example = "Carlos") String nome,
                        @RequestParam(required = false) String busca) {
                return ResponseEntity.ok(busca == null
                                ? funcionarioService.listar(nome)
                                : funcionarioService.listar(nome, busca));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    @Operation(summary = "Buscar funcionario por ID", description = "Busca um funcionario especifico pelo seu identificador unico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Funcionario encontrado", content = @Content(schema = @Schema(implementation = FuncionarioResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Funcionario nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<FuncionarioResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID do funcionario", example = "550e8400-e29b-41d4-a716-446655440000") UUID id) {
        return ResponseEntity.ok(funcionarioService.buscarPorId(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Criar novo funcionario", description = "Cadastra um novo funcionario no sistema com seus dados, tipo de usuario, organizacao e endereco.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Funcionario criado com sucesso", content = @Content(schema = @Schema(implementation = FuncionarioResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Email do funcionario ja cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        public ResponseEntity<FuncionarioResponseDTO> criar(
                        @Validated(FuncionarioRequestDTO.Criacao.class)
                        @RequestBody FuncionarioRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(funcionarioService.criar(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar funcionario", description = "Atualiza os dados de um funcionario existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Funcionario atualizado com sucesso", content = @Content(schema = @Schema(implementation = FuncionarioResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Funcionario nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Email do funcionario ja cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<FuncionarioResponseDTO> atualizar(
            @PathVariable @Parameter(description = "ID do funcionario", example = "550e8400-e29b-41d4-a716-446655440000") UUID id,
            @Valid @RequestBody FuncionarioRequestDTO request) {
        return ResponseEntity.ok(funcionarioService.atualizar(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Remover funcionario", description = "Remove um funcionario do sistema pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Funcionario removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Funcionario nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID do funcionario", example = "550e8400-e29b-41d4-a716-446655440000") UUID id) {
        funcionarioService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
