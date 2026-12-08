package com.delivery.pedidos.exception;

/** 400: o corpo da requisição está incompleto ou inválido (método de pagamento, cartão). */
public class RequisicaoInvalidaException extends RuntimeException {

    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
