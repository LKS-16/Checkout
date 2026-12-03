package com.delivery.pedidos.state;

import com.delivery.pedidos.entity.StatusPedido;

public class PedidoPago implements EstadoPedido{

    @Override
    public StatusPedido getStatus(){
        return StatusPedido.PAGO;
    }

    @Override
    public void validarTransicaoPara(StatusPedido novoStatus){
        if (novoStatus != StatusPedido.EM_PREPARO &&
                novoStatus != StatusPedido.CANCELADO) {

            throw new IllegalArgumentException("Transição de status inválida.");
        }
    }
}
