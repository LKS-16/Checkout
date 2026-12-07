package com.delivery.pedidos.dto;

public record ItemCarrinhoResponseDTO(
        Long idItem,
        Long idProduto,
        String nomeProduto,
        Long precoUnitarioCentavos,
        Integer quantidade
) {}
