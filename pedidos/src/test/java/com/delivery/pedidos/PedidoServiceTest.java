
package com.delivery.pedidos.service;

import com.delivery.pedidos.entity.Pedido;
import com.delivery.pedidos.entity.StatusPedido;
import com.delivery.pedidos.repository.PedidoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void devePermitirTransicaoDeCriadoParaPago() {
        Pedido pedido = new Pedido();
        UUID id = pedido.getId();

        when(pedidoRepository.buscarPorId(id))
                .thenReturn(Optional.of(pedido));

        when(pedidoRepository.salvar(pedido))
                .thenReturn(pedido);

        Pedido resultado = pedidoService.atualizarStatus(id, StatusPedido.PAGO);

        assertEquals(StatusPedido.PAGO, resultado.getStatus());
        verify(pedidoRepository).salvar(pedido);
    }

    @Test
    void devePermitirCancelarPedidoCriado() {
        Pedido pedido = new Pedido();
        UUID id = pedido.getId();

        when(pedidoRepository.buscarPorId(id))
                .thenReturn(Optional.of(pedido));

        when(pedidoRepository.salvar(pedido))
                .thenReturn(pedido);

        Pedido resultado = pedidoService.atualizarStatus(id, StatusPedido.CANCELADO);

        assertEquals(StatusPedido.CANCELADO, resultado.getStatus());
    }

    @Test
    void naoDevePermitirTransicaoDeCriadoParaEntregue() {
        Pedido pedido = new Pedido();
        UUID id = pedido.getId();

        when(pedidoRepository.buscarPorId(id))
                .thenReturn(Optional.of(pedido));

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.atualizarStatus(id, StatusPedido.ENTREGUE)
        );

        verify(pedidoRepository, never()).salvar(any());
    }

    @Test
    void naoDevePermitirAlterarPedidoEntregue() {
        Pedido pedido = new Pedido();
        pedido.setStatus(StatusPedido.ENTREGUE);
        UUID id = pedido.getId();

        when(pedidoRepository.buscarPorId(id))
                .thenReturn(Optional.of(pedido));

        assertThrows(
                IllegalArgumentException.class,
                () -> pedidoService.atualizarStatus(id, StatusPedido.CANCELADO)
        );

        verify(pedidoRepository, never()).salvar(any());
    }

    @Test
    void devePermitirTransicaoDePagoParaEmPreparo() {
        Pedido pedido = new Pedido();
        pedido.setStatus(StatusPedido.PAGO);
        UUID id = pedido.getId();

        when(pedidoRepository.buscarPorId(id))
                .thenReturn(Optional.of(pedido));
        when(pedidoRepository.salvar(pedido)).thenReturn(pedido);

        Pedido resultado = pedidoService.atualizarStatus(
                id, StatusPedido.EM_PREPARO
        );

        assertEquals(StatusPedido.EM_PREPARO, resultado.getStatus());
    }

    @Test
    void devePermitirTransicaoDeEmPreparoParaEmEntrega() {
        Pedido pedido = new Pedido();
        pedido.setStatus(StatusPedido.EM_PREPARO);
        UUID id = pedido.getId();

        when(pedidoRepository.buscarPorId(id))
                .thenReturn(Optional.of(pedido));
        when(pedidoRepository.salvar(pedido)).thenReturn(pedido);

        Pedido resultado = pedidoService.atualizarStatus(
                id, StatusPedido.EM_ENTREGA
        );

        assertEquals(StatusPedido.EM_ENTREGA, resultado.getStatus());
    }

    @Test
    void devePermitirTransicaoDeEmEntregaParaEntregue() {
        Pedido pedido = new Pedido();
        pedido.setStatus(StatusPedido.EM_ENTREGA);
        UUID id = pedido.getId();

        when(pedidoRepository.buscarPorId(id))
                .thenReturn(Optional.of(pedido));
        when(pedidoRepository.salvar(pedido)).thenReturn(pedido);

        Pedido resultado = pedidoService.atualizarStatus(
                id, StatusPedido.ENTREGUE
        );

        assertEquals(StatusPedido.ENTREGUE, resultado.getStatus());
    }
}
