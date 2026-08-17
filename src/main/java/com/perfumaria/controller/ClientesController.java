package com.perfumaria.controller;

import com.perfumaria.dto.cliente.ClienteRequestDTO;
import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.service.ClienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes")
public class ClientesController {

        @Autowired
        private ClienteService clienteService;

        @GetMapping
        @Operation(summary = "Listar todos os clientes", description = "Retorna a lista completa de clientes cadastrados no sistema, incluindo endereco vinculado.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista de clientes retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ClienteResponseDTO.class)))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<Page<ClienteResponseDTO>> listar(
                        @RequestParam(defaultValue = "0") @Parameter(description = "Pagina", example = "0") int page,
                        @RequestParam(defaultValue = "20") @Parameter(description = "Tamanho da pagina", example = "20") int size,
                        @RequestParam(required = false) @Parameter(description = "Filtro por nome", example = "Maria") String nome,
                        @RequestParam(required = false) @Parameter(description = "Filtro por status", example = "1") Integer status,
                        @RequestParam(required = false) @Parameter(description = "Ordenacao no formato campo,direcao", example = "nome,asc") String sort) {
                return ResponseEntity.ok(clienteService.listar(page, size, nome, status, sort));
        }

        @GetMapping("/{id}")
        @Operation(summary = "Buscar cliente por ID", description = "Busca um cliente especifico pelo seu identificador unico.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Cliente encontrado", content = @Content(schema = @Schema(implementation = ClienteResponseDTO.class))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Cliente nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<ClienteResponseDTO> buscarPorId(
                        @PathVariable @Parameter(description = "ID do cliente", example = "1") Long id) {
                return ResponseEntity.ok(clienteService.buscarPorId(id));
        }

        @GetMapping("/busca")
        @Operation(summary = "Buscar clientes por nome", description = "Busca clientes cujo nome contenha o termo informado (busca parcial com Like).")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Clientes encontrados", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ClienteResponseDTO.class)))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<List<ClienteResponseDTO>> buscarPorNome(
                        @RequestParam @Parameter(description = "Nome do cliente para busca parcial", example = "Maria") String nome) {
                return ResponseEntity.ok(clienteService.buscarPorNome(nome));
        }

        @PostMapping
        @Operation(summary = "Criar novo cliente", description = "Cadastra um novo cliente no sistema com seus dados pessoais e endereco.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Cliente criado com sucesso", content = @Content(schema = @Schema(implementation = ClienteResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "409", description = "Telefone do cliente ja cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<ClienteResponseDTO> criar(@Valid @RequestBody ClienteRequestDTO request) {
                return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criar(request));
        }

        @PutMapping("/{id}")
        @Operation(summary = "Atualizar cliente", description = "Atualiza os dados de um cliente existente. Envia todos os campos, incluindo os que nao mudaram.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Cliente atualizado com sucesso", content = @Content(schema = @Schema(implementation = ClienteResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Cliente nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "409", description = "Telefone do cliente ja cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<ClienteResponseDTO> atualizar(
                        @PathVariable @Parameter(description = "ID do cliente", example = "1") Long id,
                        @Valid @RequestBody ClienteRequestDTO request) {
                return ResponseEntity.ok(clienteService.atualizar(id, request));
        }

        @DeleteMapping("/{id}")
        @Operation(summary = "Remover cliente", description = "Remove um cliente do sistema pelo seu ID.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Cliente removido com sucesso"),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Cliente nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<Void> remover(
                        @PathVariable @Parameter(description = "ID do cliente", example = "1") Long id) {
                clienteService.remover(id);
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
}
