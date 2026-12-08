package com.delivery.pedidos.exception;

/** 422: a requisição está bem formada, mas uma regra de negócio impede a operação. */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensagem) {
        super(mensagem);
    }
}
