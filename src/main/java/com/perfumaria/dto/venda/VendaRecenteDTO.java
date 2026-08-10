package com.perfumaria.dto.venda;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Venda recente para exibição no dashboard")
public class VendaRecenteDTO {

    @Schema(description = "Nome do cliente", example = "Maria Silva")
    private String nome;

    @Schema(description = "Data e hora da venda (ISO-8601)", example = "2026-05-26T14:30:00")
    private String dataHora;

    @Schema(description = "Meio de pagamento", example = "PIX")
    private String meioPagamento;

    @Schema(description = "Status da venda", example = "FINALIZADA")
    private String status;

    @Schema(description = "Preço da venda", example = "715.00")
    private Double preco;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDataHora() { return dataHora; }
    public void setDataHora(String dataHora) { this.dataHora = dataHora; }

    public String getMeioPagamento() { return meioPagamento; }
    public void setMeioPagamento(String meioPagamento) { this.meioPagamento = meioPagamento; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }
}
