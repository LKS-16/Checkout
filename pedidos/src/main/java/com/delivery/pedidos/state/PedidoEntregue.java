package com.delivery.pedidos.state;

import com.delivery.pedidos.entity.StatusPedido;

public class PedidoEntregue implements EstadoPedido {

    @Override
    public StatusPedido getStatus() {
        return StatusPedido.ENTREGUE;
    }

    @Override
    public void validarTransicaoPara(StatusPedido novoStatus) {
        throw new IllegalArgumentException("Não é possível alterar um pedido finalizado.");
    }
}