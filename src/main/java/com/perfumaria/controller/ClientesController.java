package com.perfumaria.controller;

import com.perfumaria.dto.cliente.ClienteRequestDTO;
import com.perfumaria.dto.cliente.ClienteResponseDTO;
import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.service.ClienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes")
public class ClientesController {

        @Autowired
        private ClienteService clienteService;

        @GetMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'FUNCIONARIO')")
        @Operation(summary = "Listar clientes", description = "Retorna clientes paginados da organizacao autenticada e permite busca parcial por nome. Disponivel para ADMIN e FUNCIONARIO.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Pagina de clientes retornada com sucesso"),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "403", description = "Perfil sem permissao", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<Page<ClienteResponseDTO>> listar(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(required = false) Integer status,
                        @RequestParam(required = false)
                        @Parameter(description = "Nome do cliente para busca parcial", example = "Maria") String nome,
                        @RequestParam(required = false) String busca) {
                return ResponseEntity.ok(busca == null
                                ? clienteService.listar(page, size, status, nome)
                                : clienteService.listar(page, size, status, nome, busca));
        }

        @GetMapping("/{id:\\d+}")
        @PreAuthorize("hasRole('ADMIN')")
        @Operation(summary = "Buscar cliente por ID", description = "Operacao administrativa exclusiva para ADMIN.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Cliente encontrado", content = @Content(schema = @Schema(implementation = ClienteResponseDTO.class))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "403", description = "Acesso restrito a administradores", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Cliente nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<ClienteResponseDTO> buscarPorId(
                        @PathVariable @Parameter(description = "ID do cliente", example = "1") Long id) {
                return ResponseEntity.ok(clienteService.buscarPorId(id));
        }

        @PostMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'FUNCIONARIO')")
        @Operation(summary = "Criar novo cliente", description = "Cadastra um novo cliente para a organizacao do usuario autenticado. A organizacao e definida no servidor. Disponivel para ADMIN e FUNCIONARIO.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Cliente criado com sucesso", content = @Content(schema = @Schema(implementation = ClienteResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "403", description = "Perfil sem permissao", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "409", description = "Telefone do cliente ja cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<ClienteResponseDTO> criar(@Valid @RequestBody ClienteRequestDTO request) {
                return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criar(request));
        }

        @PutMapping("/{id:\\d+}")
        @PreAuthorize("hasRole('ADMIN')")
        @Operation(summary = "Atualizar cliente", description = "Atualiza os dados de um cliente existente. Envia todos os campos, incluindo os que nao mudaram.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Cliente atualizado com sucesso", content = @Content(schema = @Schema(implementation = ClienteResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "403", description = "Acesso restrito a administradores", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Cliente nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "409", description = "Telefone do cliente ja cadastrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<ClienteResponseDTO> atualizar(
                        @PathVariable @Parameter(description = "ID do cliente", example = "1") Long id,
                        @Valid @RequestBody ClienteRequestDTO request) {
                return ResponseEntity.ok(clienteService.atualizar(id, request));
        }

        @PatchMapping("/{id:\\d+}/reativar")
        @PreAuthorize("hasRole('ADMIN')")
        @Operation(summary = "Reativar cliente", description = "Define status 1 sem alterar os demais dados. Pode ser chamado para um cliente ja ativo e nao requer corpo.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Cliente ativo", content = @Content(schema = @Schema(implementation = ClienteResponseDTO.class))),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "403", description = "Acesso restrito a administradores", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Cliente nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<ClienteResponseDTO> reativar(
                        @PathVariable @Parameter(description = "ID do cliente", example = "1") Long id) {
                return ResponseEntity.ok(clienteService.reativar(id));
        }

        @DeleteMapping("/{id:\\d+}")
        @PreAuthorize("hasRole('ADMIN')")
        @Operation(summary = "Remover cliente", description = "Desativa o cliente definindo status 0 (soft delete), preservando seus dados para reativacao.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Cliente removido com sucesso"),
                        @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "403", description = "Acesso restrito a administradores", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Cliente nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
        })
        public ResponseEntity<Void> remover(
                        @PathVariable @Parameter(description = "ID do cliente", example = "1") Long id) {
                clienteService.remover(id);
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
}
