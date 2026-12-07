package com.delivery.pedidos.dto;

import java.util.List;
import java.util.UUID;

public record CarrinhoResponseDTO(
        UUID idCarrinho,
        UUID idUsuario,
        Long idRestaurante,
        String codigoCupom,
        Long descontoCentavos,
        List<ItemCarrinhoResponseDTO> itens,
        Long subtotal,
        Long total
) {}
