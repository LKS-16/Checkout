
package com.delivery.pedidos.state;

import com.delivery.pedidos.entity.StatusPedido;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PedidosStateTest {

    @Test
    void deveCriarEstadoCorrespondenteAoStatus() {
        for (StatusPedido status : StatusPedido.values()) {
            EstadoPedido estado = EstadoPedidoFactory.obterEstado(status);

            assertNotNull(estado);
            assertEquals(status, estado.getStatus());
        }
    }

    @Test
    void naoDeveCriarEstadoComStatusNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EstadoPedidoFactory.obterEstado(null)
        );
    }

    @Test
    void devePermitirTransicoesValidas() {
        assertDoesNotThrow(() ->
                EstadoPedidoFactory.obterEstado(StatusPedido.CRIADO)
                        .validarTransicaoPara(StatusPedido.PAGO));

        assertDoesNotThrow(() ->
                EstadoPedidoFactory.obterEstado(StatusPedido.CRIADO)
                        .validarTransicaoPara(StatusPedido.CANCELADO));

        assertDoesNotThrow(() ->
                EstadoPedidoFactory.obterEstado(StatusPedido.PAGO)
                        .validarTransicaoPara(StatusPedido.EM_PREPARO));

        assertDoesNotThrow(() ->
                EstadoPedidoFactory.obterEstado(StatusPedido.PAGO)
                        .validarTransicaoPara(StatusPedido.CANCELADO));

        assertDoesNotThrow(() ->
                EstadoPedidoFactory.obterEstado(StatusPedido.EM_PREPARO)
                        .validarTransicaoPara(StatusPedido.EM_ENTREGA));

        assertDoesNotThrow(() ->
                EstadoPedidoFactory.obterEstado(StatusPedido.EM_PREPARO)
                        .validarTransicaoPara(StatusPedido.CANCELADO));

        assertDoesNotThrow(() ->
                EstadoPedidoFactory.obterEstado(StatusPedido.EM_ENTREGA)
                        .validarTransicaoPara(StatusPedido.ENTREGUE));
    }

    @Test
    void deveRejeitarTransicoesInvalidas() {
        assertThrows(IllegalArgumentException.class, () ->
                EstadoPedidoFactory.obterEstado(StatusPedido.CRIADO)
                        .validarTransicaoPara(StatusPedido.ENTREGUE));

        assertThrows(IllegalArgumentException.class, () ->
                EstadoPedidoFactory.obterEstado(StatusPedido.PAGO)
                        .validarTransicaoPara(StatusPedido.CRIADO));

        assertThrows(IllegalArgumentException.class, () ->
                EstadoPedidoFactory.obterEstado(StatusPedido.EM_PREPARO)
                        .validarTransicaoPara(StatusPedido.CRIADO));

        assertThrows(IllegalArgumentException.class, () ->
                EstadoPedidoFactory.obterEstado(StatusPedido.EM_ENTREGA)
                        .validarTransicaoPara(StatusPedido.CANCELADO));
    }

    @Test
    void naoDevePermitirAlterarEstadoEntregue() {
        assertThrows(IllegalArgumentException.class, () ->
                EstadoPedidoFactory.obterEstado(StatusPedido.ENTREGUE)
                        .validarTransicaoPara(StatusPedido.CANCELADO));
    }

    @Test
    void naoDevePermitirAlterarEstadoCancelado() {
        assertThrows(IllegalArgumentException.class, () ->
                EstadoPedidoFactory.obterEstado(StatusPedido.CANCELADO)
                        .validarTransicaoPara(StatusPedido.PAGO));
    }

    @Test
    void naoDeveAceitarNovoStatusNulo() {
        for (StatusPedido status : StatusPedido.values()) {
            EstadoPedido estado = EstadoPedidoFactory.obterEstado(status);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> estado.validarTransicaoPara(null)
            );
        }
    }
}
