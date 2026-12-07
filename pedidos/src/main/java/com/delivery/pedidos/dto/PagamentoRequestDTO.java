package com.delivery.pedidos.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PagamentoRequestDTO(
        @JsonProperty("pedido_id")
        String pedidoId,
        String metodo,
        CartaoDTO cartao
) {
    public record CartaoDTO(
            String numero,
            String titular,
            String validade,
            String cvv
    ) {}
}