
package com.delivery.pedidos.service;

import com.delivery.pedidos.entity.Pedido;
import com.delivery.pedidos.entity.StatusPedido;
import com.delivery.pedidos.repository.PedidoRepository;
import com.delivery.pedidos.state.EstadoPedido;
import com.delivery.pedidos.state.EstadoPedidoFactory;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public Pedido salvar(Pedido pedido) {
        return pedidoRepository.salvar(pedido);
    }

    public Pedido buscarPorId(UUID id) {
        return pedidoRepository.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pedido não encontrado."));
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.listarTodos();
    }

    public Pedido atualizarStatus(UUID id, StatusPedido novoStatus) {

        Pedido pedido = buscarPorId(id);

        if (novoStatus == null) {
            throw new IllegalArgumentException("O novo status não pode ser nulo.");
        }

        EstadoPedido estadoAtual =
                EstadoPedidoFactory.obterEstado(pedido.getStatus());

        estadoAtual.validarTransicaoPara(novoStatus);

        pedido.setStatus(novoStatus);

        return pedidoRepository.salvar(pedido);
    }

    public void deletar(UUID id) {
        Pedido pedido = buscarPorId(id);
        pedidoRepository.deletar(pedido.getId());
    }
}
