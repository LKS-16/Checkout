package com.delivery.pedidos.exception;

/** 404: o pedido não existe. */
public class PedidoNaoEncontradoException extends RuntimeException {

    public PedidoNaoEncontradoException() {
        super("Pedido não encontrado!");
    }
}
