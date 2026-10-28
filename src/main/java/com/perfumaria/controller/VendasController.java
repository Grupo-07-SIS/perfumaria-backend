package com.perfumaria.controller;

import com.perfumaria.dto.error.ErrorResponseDTO;
import com.perfumaria.dto.produto.ProdutoResponseDTO;
import com.perfumaria.dto.venda.VendaFiltroDTO;
import com.perfumaria.dto.venda.VendaPatchRequestDTO;
import com.perfumaria.dto.venda.FinalizarPedidoRequestDTO;
import com.perfumaria.dto.venda.VendaRecenteDTO;
import com.perfumaria.dto.venda.VendaRequestDTO;
import com.perfumaria.dto.venda.VendaResponseDTO;
import com.perfumaria.dto.venda.VendaResumoDTO;
import com.perfumaria.dto.venda.VendasOnlineDTO;
import com.perfumaria.model.CanalVendaOnline;
import com.perfumaria.model.TipoVenda;
import com.perfumaria.service.VendaService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vendas")
@Tag(name = "Vendas")
public class VendasController {

    @Autowired
    private VendaService vendaService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Listar todas as vendas", description = "Retorna as vendas da organizacao de forma paginada, com filtros opcionais aplicados no banco de dados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagina de vendas retornada com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = VendaResponseDTO.class)))),
            @ApiResponse(responseCode = "400", description = "Paginacao ou filtros invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Page<VendaResponseDTO>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) TipoVenda tipoVenda,
            @RequestParam(required = false) Boolean vendaFinalizada,
            @RequestParam(required = false) Boolean vendaCancelada,
            @RequestParam(required = false) CanalVendaOnline canalVendaOnline,
            @RequestParam(required = false) String nomeCliente,
            @RequestParam(required = false) @Parameter(description = "Busca pelo nome do cliente ou pelo ID da venda (aceita 'V-123')", example = "Maria") String busca,
            @RequestParam(required = false) @Parameter(description = "Forma de pagamento; aceita codigo ou rotulo (PIX, CARTAO_CREDITO, 'Cartao de credito'...)", example = "PIX") String formaPagamento,
            @RequestParam(defaultValue = "false") @Parameter(description = "Quando true, omite vendas PENDENTES") boolean excluirPendentes) {
        return ResponseEntity.ok(vendaService.listar(page, size, new VendaFiltroDTO(tipoVenda, vendaFinalizada,
                vendaCancelada, canalVendaOnline, nomeCliente, busca, formaPagamento, excluirPendentes)));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'FUNCIONARIO')")
    @GetMapping("/pedidos-online")
    @Operation(summary = "Listar pedidos online", description = "Lista somente vendas ONLINE da organizacao autenticada para ADMIN e FUNCIONARIO.")
    public ResponseEntity<Page<VendaResponseDTO>> listarPedidosOnline(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(vendaService.listar(page, size, TipoVenda.ONLINE, null, null, null, null));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'FUNCIONARIO')")
    @GetMapping("/pedidos-online/{id}")
    public ResponseEntity<VendaResponseDTO> buscarPedidoOnline(@PathVariable Long id) {
        return ResponseEntity.ok(vendaService.buscarPedidoOnline(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'FUNCIONARIO')")
    @PatchMapping("/pedidos-online/{id}/finalizar")
    @Operation(summary = "Finalizar pedido online", description = "Finaliza somente pedidos ONLINE nao cancelados da organizacao autenticada. Permite ADMIN e FUNCIONARIO; rastreio opcional para WhatsApp. Nao permite alterar pagamento, desconto ou canal.")
    public ResponseEntity<VendaResponseDTO> finalizarPedidoOnline(@PathVariable Long id,
            @Valid @RequestBody FinalizarPedidoRequestDTO request) {
        return ResponseEntity.ok(vendaService.finalizarPedidoOnline(id, request.getCodigoRastreio()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    @Operation(summary = "Buscar venda por ID", description = "Busca os detalhes completos de uma venda especifica, incluindo status, subtotal, frete e itens.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venda encontrada", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Venda nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<VendaResponseDTO> buscarPorId(
            @PathVariable @Parameter(description = "ID da venda", example = "1") Long id) {
        return ResponseEntity.ok(vendaService.buscarPorId(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/cliente")
    @Operation(summary = "Listar vendas por nome do cliente", description = "Retorna todas as vendas associadas a um cliente buscando pelo nome.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vendas do cliente", content = @Content(array = @ArraySchema(schema = @Schema(implementation = VendaResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<VendaResponseDTO>> listarPorCliente(
            @RequestParam @Parameter(description = "Nome do cliente", example = "Maria") String nomeCliente) {
        return ResponseEntity.ok(vendaService.buscarPorCliente(nomeCliente));
    }

    @GetMapping("/itens-busca")
    @Operation(summary = "Buscar itens para adicionar na venda", description = "Busca produtos disponiveis para adicionar como itens em uma venda.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produtos encontrados", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProdutoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<ProdutoResponseDTO>> buscarItensParaVenda(
            @RequestParam @Parameter(description = "Termo de busca pelo nome do produto", example = "Sauvage") String nome) {
        return ResponseEntity.ok(vendaService.buscarItensParaVenda(nome));
    }

    @GetMapping("/recentes")
    @Operation(summary = "Vendas recentes", description = "Retorna as ultimas vendas registradas com nome do cliente, data e hora, meio de pagamento, status e preco.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vendas recentes retornadas com sucesso", content = @Content(array = @ArraySchema(schema = @Schema(implementation = VendaRecenteDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<List<VendaRecenteDTO>> vendasRecentes(
            @RequestParam(defaultValue = "5") @Parameter(description = "Quantidade de vendas a retornar", example = "5") Integer limite) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/resumo")
    @Operation(summary = "Resumo geral de vendas", description = "Retorna o resumo consolidado de vendas da organizacao: total, finalizadas, canceladas, pendentes e faturamento das finalizadas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resumo geral de vendas", content = @Content(schema = @Schema(implementation = VendaResumoDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<VendaResumoDTO> resumo() {
        return ResponseEntity.ok(vendaService.resumo());
    }

    @GetMapping("/online")
    @Operation(summary = "Métricas de vendas online", description = "Retorna as metricas do canal de vendas online: pendentes, finalizadas e total de pedidos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Metricas de vendas online", content = @Content(schema = @Schema(implementation = VendasOnlineDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<VendasOnlineDTO> vendasOnline() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'FUNCIONARIO')")
    @PostMapping
    @Operation(summary = "Registrar nova venda", description = "Registra uma nova venda com os itens, forma de pagamento e tipo. Vendas presenciais sao criadas FINALIZADAS; vendas online sao criadas PENDENTES. O preco total de cada item e calculado automaticamente (valor unitario x quantidade).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venda registrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> criar(@Valid @RequestBody VendaRequestDTO request) {
        vendaService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar venda", description = "Status PENDENTE e exclusivo de vendas ONLINE. Codigo de rastreio so pode existir se o estado resultante for FINALIZADA, ONLINE e WHATSAPP. Pode ser enviado junto com a finalizacao. Remova o codigo antes de mudar para um estado incompativel.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venda atualizada com sucesso", content = @Content(schema = @Schema(implementation = VendaResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Venda nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<VendaResponseDTO> atualizar(
            @PathVariable @Parameter(description = "ID da venda", example = "1") Long id,
            @Valid @RequestBody VendaPatchRequestDTO request) {
        return ResponseEntity.ok(vendaService.atualizar(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/codigo-rastreio")
    @Operation(summary = "Remover codigo de rastreio", description = "Remove apenas o codigo de rastreio de uma venda da organizacao autenticada. Exclusivo para ADMIN. Retorna 204 mesmo se o codigo ja estiver ausente.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Codigo de rastreio removido ou ja ausente"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Perfil sem permissao", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Venda nao encontrada na organizacao", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> removerCodigoRastreio(
            @PathVariable @Parameter(description = "ID da venda", example = "1") Long id) {
        vendaService.removerCodigoRastreio(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Remover venda", description = "Remove uma venda do sistema pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Venda removida com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autorizado", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Venda nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    public ResponseEntity<Void> remover(
            @PathVariable @Parameter(description = "ID da venda", example = "1") Long id) {
        vendaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
