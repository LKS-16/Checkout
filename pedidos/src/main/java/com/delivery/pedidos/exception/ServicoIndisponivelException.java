package com.delivery.pedidos.exception;

/** 503: um serviço do qual o Pedidos depende (Carrinho, Pagamentos) não respondeu. */
public class ServicoIndisponivelException extends RuntimeException {

    public ServicoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
