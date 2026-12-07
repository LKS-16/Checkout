package com.delivery.pedidos.dto;

import java.util.UUID;

public record CheckoutResponseDTO(
        UUID pedidoId,
        String status,
        Long valorTotalCentavos
) {}
