package com.delivery.pedidos.state;

import com.delivery.pedidos.entity.StatusPedido;

public class PedidoEmPreparo implements EstadoPedido{

    @Override
    public StatusPedido getStatus()
    {
        return StatusPedido.EM_PREPARO;
    }

    @Override
    public void validarTransicaoPara(StatusPedido novoStatus){
        if (novoStatus != StatusPedido.EM_ENTREGA &&
                novoStatus != StatusPedido.CANCELADO) {

            throw new IllegalArgumentException("Transição de status inválida.");
        }
    }
}
