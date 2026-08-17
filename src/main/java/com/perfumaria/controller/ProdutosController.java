package com.perfumaria.controller;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.model.Genero;
import com.perfumaria.model.Medida;
import com.perfumaria.service.ProdutoService;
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
@RequestMapping("/produtos")
@Tag(name = "Produtos")
public class ProdutosController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    @Operation(summary = "Listar todos os produtos", description = "Retorna a lista completa de produtos cadastrados, com dados de categoria e organizacao.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de produtos retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        public ResponseEntity<Page<ProdutoResponseDTO>> listar(
                        @RequestParam(defaultValue = "0") @Parameter(description = "Pagina", example = "0") int page,
                        @RequestParam(defaultValue = "20") @Parameter(description = "Tamanho da pagina", example = "20") int size,
                        @RequestParam(required = false) @Parameter(description = "Filtro por nome", example = "Sauvage") String nome,
                        @RequestParam(required = false) @Parameter(description = "Filtro por categoria", example = "1") Long categoriaId,
                        @RequestParam(required = false) @Parameter(description = "Filtro por status", example = "1") Integer status,
                        @RequestParam(required = false) @Parameter(description = "Filtro por marca", example = "Dior") String marca,
                        @RequestParam(required = false) @Parameter(description = "Filtro por genero", example = "MASCULINO") Genero genero,
                        @RequestParam(required = false) @Parameter(description = "Filtro por medida", example = "ML") Medida medida,
                        @RequestParam(required = false) @Parameter(description = "Ordenacao no formato campo,direcao", example = "nome,asc") String sort) {
                return ResponseEntity.ok(produtoService.listar(page, size, nome, categoriaId, status, marca, genero, medida, sort));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar produto por ID", description = "Busca um produto especifico pelo seu identificador unico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto encontrado", content = @Content(schema = @Schema(implementation = ProdutoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Produto nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID do produto", example = "1") Long id) {
        return ResponseEntity.ok(produtoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar novo produto", description = "Cadastra um novo produto no sistema com nome, marca, preco, volume, categoria e organizacao.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produto criado com sucesso", content = @Content(schema = @Schema(implementation = ProdutoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<ProdutoResponseDTO> criar(@Valid @RequestBody ProdutoRequestDTO request) {
        ProdutoResponseDTO criado = produtoService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar produto", description = "Atualiza os dados de um produto existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso", content = @Content(schema = @Schema(implementation = ProdutoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Produto nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @PathVariable @Parameter(description = "ID do produto", example = "1") Long id,
            @Valid @RequestBody ProdutoRequestDTO request) {
        return ResponseEntity.ok(produtoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover produto", description = "Remove um produto do sistema pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produto removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Produto nao encontrado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID do produto", example = "1") Long id) {
        produtoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/busca")
    @Operation(summary = "Buscar produtos por nome", description = "Filtra produtos cujo nome contenha o termo informado (busca parcial).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produtos encontrados", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<ProdutoResponseDTO>> buscarPorNome(
            @RequestParam @Parameter(description = "Termo de busca pelo nome do produto", example = "Sauvage") String nome) {
        return ResponseEntity.ok(produtoService.buscarPorNome(nome));
    }

    @GetMapping("/categoria/{categoriaId}")
    @Operation(summary = "Filtrar produtos por categoria", description = "Retorna todos os produtos que pertencem a uma categoria especifica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produtos da categoria", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<ProdutoResponseDTO>> buscarPorCategoria(
            @PathVariable @Parameter(description = "ID da categoria", example = "1") Long categoriaId) {
        return ResponseEntity.ok(produtoService.filtrarPorCategoria(categoriaId));
    }
}
