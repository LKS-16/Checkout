package com.delivery.pedidos.state;

import com.delivery.pedidos.entity.StatusPedido;

public class PedidoEmEntrega implements EstadoPedido{

    @Override
    public StatusPedido getStatus()
    {
        return StatusPedido.EM_ENTREGA;
    }

    @Override
    public void validarTransicaoPara(StatusPedido novoStatus) {
        if (novoStatus != StatusPedido.ENTREGUE) {

            throw new IllegalArgumentException("Transição de status inválida.");
        }
    }
}
