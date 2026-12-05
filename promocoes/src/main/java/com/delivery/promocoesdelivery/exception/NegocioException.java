package com.delivery.promocoesdelivery.exception;


import org.springframework.http.HttpStatus;

public class NegocioException extends RuntimeException {
    private final HttpStatus status;

    public NegocioException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static NegocioException naoEncontrado(String msg) {
        return new NegocioException(HttpStatus.NOT_FOUND, msg);
    }

    public static NegocioException requisicaoInvalida(String msg) {
        return new NegocioException(HttpStatus.BAD_REQUEST, msg);
    }
}
