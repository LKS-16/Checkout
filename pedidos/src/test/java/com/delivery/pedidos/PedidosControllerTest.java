
package com.delivery.pedidos.controller;

import com.delivery.pedidos.entity.Pedido;
import com.delivery.pedidos.entity.StatusPedido;
import com.delivery.pedidos.service.PedidoService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidosControllerTest {

    @Mock
    private PedidoService pedidoService;

    @InjectMocks
    private PedidoController pedidoController;

    @Test
    void deveCriarPedido() {
        Pedido pedido = new Pedido();

        when(pedidoService.salvar(pedido)).thenReturn(pedido);

        ResponseEntity<Pedido> resposta =
                pedidoController.criar(pedido);

        assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals(pedido, resposta.getBody());
    }

    @Test
    void deveListarTodosOsPedidos() {
        List<Pedido> pedidos = List.of(
                new Pedido(),
                new Pedido()
        );

        when(pedidoService.listarTodos()).thenReturn(pedidos);

        ResponseEntity<List<Pedido>> resposta =
                pedidoController.listarTodos();

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals(2, resposta.getBody().size());
    }

    @Test
    void deveBuscarPedidoPorId() {
        Pedido pedido = new Pedido();
        UUID id = pedido.getId();

        when(pedidoService.buscarPorId(id)).thenReturn(pedido);

        ResponseEntity<Pedido> resposta =
                pedidoController.buscarPorId(id);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals(pedido, resposta.getBody());
    }

    @Test
    void deveDeletarPedido() {
        Pedido pedido = new Pedido();
        UUID id = pedido.getId();

        doNothing().when(pedidoService).deletar(id);

        ResponseEntity<Void> resposta =
                pedidoController.deletar(id);

        assertEquals(HttpStatus.NO_CONTENT, resposta.getStatusCode());
        assertNull(resposta.getBody());

        verify(pedidoService).deletar(id);
    }

    @Test
    void deveAtualizarStatusDoPedido() {
        Pedido pedido = new Pedido();
        UUID id = pedido.getId();

        when(pedidoService.atualizarStatus(id, StatusPedido.PAGO))
                .thenReturn(pedido);

        ResponseEntity<Pedido> resposta =
                pedidoController.atualizarStatus(id, StatusPedido.PAGO);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals(pedido, resposta.getBody());
    }
}
