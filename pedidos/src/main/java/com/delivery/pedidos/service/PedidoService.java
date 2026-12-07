package com.delivery.pedidos.service;

import com.delivery.pedidos.dto.CheckoutRequestDTO;
import com.delivery.pedidos.dto.CheckoutResponseDTO;
import com.delivery.pedidos.dto.PedidoResponseDTO;

import java.util.UUID;

public interface PedidoService {

    PedidoResponseDTO buscarPorId(UUID id, String clienteId);

    CheckoutResponseDTO realizarCheckout(
            CheckoutRequestDTO dto,
            String clienteId,
            String token
    );

    CheckoutResponseDTO tentarPagamento(
            UUID pedidoId,
            CheckoutRequestDTO dto,
            String clienteId,
            String token
    );
}
