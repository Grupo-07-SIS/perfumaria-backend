package com.perfumaria.controller;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.produto.ProdutoRequestDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.produto.ProdutoSelectDTO;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
@Tag(name = "Produtos")
public class ProdutosController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping
    @Operation(summary = "Listar produtos", description = "Retorna produtos ativos por padrao. Use status=0 para consultar os produtos inativados definitivamente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de produtos retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
        public ResponseEntity<Page<ProdutoResponseDTO>> listar(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(required = false) Integer status,
                        @RequestParam(required = false) String marca,
                        @RequestParam(required = false) String nome,
                        @RequestParam(required = false) Long categoriaId,
                        @RequestParam(required = false) Integer estoqueMin,
                        @RequestParam(required = false) Integer estoqueMax,
                        @RequestParam(required = false) String tipoProduto,
                        @RequestParam(defaultValue = "nome,asc") String ordenacao) {
                return ResponseEntity.ok(produtoService.listar(page, size, status, marca, nome, categoriaId,
                                ordenacao, estoqueMin, estoqueMax, tipoProduto));
    }

    @GetMapping("/filtros/categorias")
    @Operation(summary = "Listar categorias com produtos ativos por tipo",
            description = "Retorna os IDs das categorias com produtos ativos do tipo informado na organizacao autenticada, sem paginacao.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "IDs de categorias retornados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Tipo de produto nao informado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<Long>> listarCategoriasAtivasPorTipo(@RequestParam String tipoProduto) {
        return ResponseEntity.ok(produtoService.listarCategoriasAtivasPorTipo(tipoProduto));
    }

    @GetMapping("/id/{id}")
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
    @Operation(summary = "Atualizar produto", description = "Atualiza os dados de um produto ativo. Produtos inativados definitivamente nao podem ser alterados nem reativados.")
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
    @Operation(summary = "Inativar produto", description = "Inativa definitivamente o produto e seus precos fracionados, preservando vinculos e historico de vendas. Nao permite reativacao; cadastre um novo produto para novos vinculos.")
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

    @GetMapping("/categoria/{nomeCategoria}")
    @Operation(summary = "Buscar produtos por categoria", description = "Retorna os produtos da categoria informada, com apenas id e nome para uso em selects.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produtos encontrados", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoSelectDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Categoria nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<ProdutoSelectDTO>> buscarPorCategoriaNome(
            @PathVariable @Parameter(description = "Nome da categoria", example = "Perfume") String nomeCategoria) {
        return ResponseEntity.ok(produtoService.buscarPorCategoriaNome(nomeCategoria));
    }

    @GetMapping("/{nomeCategoria}")
    @Operation(summary = "Buscar produtos por categoria pelo nome em URL", description = "Alias para /produtos/categoria/{nomeCategoria}. Ex.: /produtos/Perfume e /produtos/Body%20Splash.")
    public ResponseEntity<List<ProdutoSelectDTO>> buscarPorCategoriaNomeAlias(
            @PathVariable @Parameter(description = "Nome da categoria", example = "Perfume") String nomeCategoria) {
        return ResponseEntity.ok(produtoService.buscarPorCategoriaNome(nomeCategoria));
    }
}
