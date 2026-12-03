package com.delivery.pedidos.state;

import com.delivery.pedidos.entity.StatusPedido;

public interface EstadoPedido {

    StatusPedido getStatus();

    void validarTransicaoPara(StatusPedido novoStatus);
}