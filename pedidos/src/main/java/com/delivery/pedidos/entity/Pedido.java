
package com.delivery.pedidos.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class Pedido {

    private UUID id;
    private UUID clienteId;
    private UUID carrinhoId;
    private StatusPedido status;
    private long totalCentavos;
    private LocalDateTime criadoEm;

    public Pedido() {
        this.id = UUID.randomUUID();
        this.status = StatusPedido.CRIADO;
        this.totalCentavos = 0;
        this.criadoEm = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public UUID getCarrinhoId() {
        return carrinhoId;
    }

    public void setCarrinhoId(UUID carrinhoId) {
        this.carrinhoId = carrinhoId;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public long getTotalCentavos() {
        return totalCentavos;
    }

    public void setTotalCentavos(long totalCentavos) {
        if (totalCentavos < 0) {
            throw new IllegalArgumentException("O total não pode ser negativo.");
        }
        this.totalCentavos = totalCentavos;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
