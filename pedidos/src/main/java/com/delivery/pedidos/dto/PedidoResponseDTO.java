package com.delivery.pedidos.dto;

import java.util.UUID;

public record PedidoResponseDTO(
        UUID id,
        String cliente_id,
        String restaurante_id,
        Long valor_total_centavos,
        String status
) {}
