package com.delivery.pedidos.exception;

/** 409: o Financeiro recusou o pagamento (código PAGAMENTO_RECUSADO). */
public class PagamentoRecusadoException extends RuntimeException {

    public PagamentoRecusadoException(String mensagem) {
        super(mensagem);
    }
}
