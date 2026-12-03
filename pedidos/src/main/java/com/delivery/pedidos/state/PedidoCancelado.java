package com.delivery.pedidos.state;

import com.delivery.pedidos.entity.StatusPedido;

public class PedidoCancelado implements EstadoPedido{

    @Override
    public StatusPedido getStatus()
    {
        return StatusPedido.CANCELADO;
    }

    @Override
    public void validarTransicaoPara(StatusPedido novoStatus){
        throw new IllegalArgumentException("Não é possível alterar um pedido finalizado.");
    }
}