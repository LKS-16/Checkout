package com.delivery.pedidos.dto;

/** Mesmo formato de erro do Carrinho e das outras equipes: {"erro": true, "mensagem": "..."}. */
public record ErroResponseDTO(
        boolean erro,
        String mensagem
) {
    public static ErroResponseDTO de(String mensagem) {
        return new ErroResponseDTO(true, mensagem);
    }
}
