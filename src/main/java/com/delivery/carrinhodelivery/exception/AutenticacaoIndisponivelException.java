package com.delivery.carrinhodelivery.exception;

public class AutenticacaoIndisponivelException extends RuntimeException {
    public AutenticacaoIndisponivelException(
            String message,
            Throwable causa) {
        super(
                message,
                causa);
    }
}
