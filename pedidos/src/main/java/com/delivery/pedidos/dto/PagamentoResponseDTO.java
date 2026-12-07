package com.delivery.pedidos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PagamentoResponseDTO(
        String status,
        String mensagem
) {}