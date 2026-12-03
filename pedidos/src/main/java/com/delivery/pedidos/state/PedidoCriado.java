package com.delivery.pedidos.state;
import com.delivery.pedidos.entity.StatusPedido;

public class PedidoCriado implements EstadoPedido{

    @Override
    public StatusPedido getStatus()
    {
        return StatusPedido.CRIADO;
    }

    @Override
    public void validarTransicaoPara(StatusPedido novoStatus){
            if (novoStatus != StatusPedido.PAGO &&
                    novoStatus != StatusPedido.CANCELADO) {

                throw new IllegalArgumentException("Transição de status inválida.");
            }
    }
}
