package com.delivery.pedidos.state;

import com.delivery.pedidos.entity.StatusPedido;

public class EstadoPedidoFactory {
    public static EstadoPedido obterEstado(StatusPedido status) {

        if (status == null) {
            throw new IllegalArgumentException("O status do pedido não pode ser nulo.");
        }

        return switch (status) {
            case CRIADO -> new PedidoCriado();
            case PAGO -> new PedidoPago();
            case EM_PREPARO -> new PedidoEmPreparo();
            case EM_ENTREGA -> new PedidoEmEntrega();
            case ENTREGUE -> new PedidoEntregue();
            case CANCELADO -> new PedidoCancelado();
        };
    }
}
