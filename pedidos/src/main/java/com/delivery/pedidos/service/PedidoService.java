package com.delivery.pedidos.service;

import com.delivery.pedidos.entity.Pedido;
import com.delivery.pedidos.repository.PedidoRepository;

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

    public void deletar(UUID id) {
        Pedido pedido = buscarPorId(id);
        pedidoRepository.deletar(pedido.getId());
    }
}