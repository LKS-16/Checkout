
package com.delivery.pedidos.repository;

import com.delivery.pedidos.entity.Pedido;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PedidoRepositoryTest {

    private PedidoRepository repository;

    @BeforeEach
    void configurar() {
        repository = new PedidoRepository();
    }

    @Test
    void deveSalvarPedido() {
        Pedido pedido = new Pedido();

        Pedido resultado = repository.salvar(pedido);

        assertNotNull(resultado);
        assertEquals(pedido, resultado);
    }

    @Test
    void deveBuscarPedidoExistente() {
        Pedido pedido = new Pedido();
        repository.salvar(pedido);

        Optional<Pedido> resultado =
                repository.buscarPorId(pedido.getId());

        assertTrue(resultado.isPresent());
        assertEquals(pedido, resultado.get());
    }

    @Test
    void naoDeveEncontrarPedidoInexistente() {
        UUID idInexistente = UUID.randomUUID();

        Optional<Pedido> resultado =
                repository.buscarPorId(idInexistente);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveListarTodosOsPedidos() {
        Pedido pedido1 = new Pedido();
        Pedido pedido2 = new Pedido();

        repository.salvar(pedido1);
        repository.salvar(pedido2);

        List<Pedido> resultado = repository.listarTodos();

        assertEquals(2, resultado.size());
        assertTrue(resultado.contains(pedido1));
        assertTrue(resultado.contains(pedido2));
    }

    @Test
    void deveDeletarPedidoExistente() {
        Pedido pedido = new Pedido();
        repository.salvar(pedido);

        boolean resultado = repository.deletar(pedido.getId());

        assertTrue(resultado);
        assertTrue(repository.buscarPorId(pedido.getId()).isEmpty());
    }

    @Test
    void naoDeveDeletarPedidoInexistente() {
        UUID idInexistente = UUID.randomUUID();

        boolean resultado = repository.deletar(idInexistente);

        assertFalse(resultado);
    }
}
