package com.delivery.carrinhodelivery.dto;

import jakarta.validation.constraints.NotBlank;

public record AplicarCupomDTO(
        @NotBlank(message = "O código do cupom é obrigatório")
        String codigo
) {
}
