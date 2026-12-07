package com.delivery.pedidos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PagamentoResponseDTO(
        String id,

        @JsonProperty("pedido_id")
        String pedidoId,

        @JsonProperty("cliente_id")
        String clienteId,

        @JsonProperty("valor_centavos")
        Long valorCentavos,

        String metodo,

        String status,

        @JsonProperty("motivo_recusa")
        String motivoRecusa
) {}