
package com.delivery.pedidos.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PedidosEntityTest {

    @Test
    void deveCriarPedidoComValoresPadrao() {
        Pedido pedido = new Pedido();

        assertNotNull(pedido.getId());
        assertEquals(StatusPedido.CRIADO, pedido.getStatus());
        assertEquals(0, pedido.getTotalCentavos());
        assertNotNull(pedido.getCriadoEm());
    }

    @Test
    void deveDefinirEConsultarClienteId() {
        Pedido pedido = new Pedido();
        UUID clienteId = UUID.randomUUID();

        pedido.setClienteId(clienteId);

        assertEquals(clienteId, pedido.getClienteId());
    }

    @Test
    void deveDefinirEConsultarCarrinhoId() {
        Pedido pedido = new Pedido();
        UUID carrinhoId = UUID.randomUUID();

        pedido.setCarrinhoId(carrinhoId);

        assertEquals(carrinhoId, pedido.getCarrinhoId());
    }

    @Test
    void deveDefinirEConsultarStatus() {
        Pedido pedido = new Pedido();

        pedido.setStatus(StatusPedido.PAGO);

        assertEquals(StatusPedido.PAGO, pedido.getStatus());
    }

    @Test
    void deveDefinirTotalEmCentavos() {
        Pedido pedido = new Pedido();

        pedido.setTotalCentavos(5000);

        assertEquals(5000, pedido.getTotalCentavos());
    }

    @Test
    void naoDeveAceitarTotalNegativo() {
        Pedido pedido = new Pedido();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> pedido.setTotalCentavos(-100)
        );

        assertEquals("O total não pode ser negativo.", exception.getMessage());
    }

    @Test
    void deveRegistrarDataDeCriacao() {
        Pedido pedido = new Pedido();

        LocalDateTime agora = LocalDateTime.now();

        assertNotNull(pedido.getCriadoEm());
        assertFalse(pedido.getCriadoEm().isAfter(agora));
    }
}
