package com.delivery.pedidos.repository;

import com.delivery.pedidos.entity.Pedido;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PedidoRepository {

    private final Map<UUID, Pedido> pedidos = new HashMap<>();

    public Pedido salvar(Pedido pedido) {
        pedidos.put(pedido.getId(), pedido);
        return pedido;
    }

    public Optional<Pedido> buscarPorId(UUID id) {
        return Optional.ofNullable(pedidos.get(id));
    }

    public List<Pedido> listarTodos() {
        return new ArrayList<>(pedidos.values());
    }

    public boolean deletar(UUID id) {
        return pedidos.remove(id) != null;
    }
}