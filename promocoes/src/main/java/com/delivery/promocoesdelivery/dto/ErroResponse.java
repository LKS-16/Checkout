package com.delivery.promocoesdelivery.dto;


public record ErroResponse(
        boolean erro,
        String mensagem
) {

    public static ErroResponse de(String mensagem) {
        return new ErroResponse(true, mensagem);
    }
}
