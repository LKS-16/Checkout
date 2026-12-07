package com.delivery.carrinhodelivery.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ValidacaoCupomDTO(
        boolean valido,
        long descontoCentavos,
        String mensagem
) {}
