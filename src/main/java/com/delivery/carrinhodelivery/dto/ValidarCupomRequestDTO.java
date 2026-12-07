package com.delivery.carrinhodelivery.dto;

public record ValidarCupomRequestDTO(
        String codigo,
        Long subtotalCentavos
) {}
