package com.delivery.pedidos.exception;

public class AutenticacaoIndisponivelException extends RuntimeException {

    public AutenticacaoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
