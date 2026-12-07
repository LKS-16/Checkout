package com.delivery.pedidos.dto;

public record CheckoutRequestDTO(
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