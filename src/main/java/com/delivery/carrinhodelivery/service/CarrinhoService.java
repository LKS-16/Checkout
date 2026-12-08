package com.delivery.carrinhodelivery.service;

import com.delivery.carrinhodelivery.dto.AdicionarItemDTO;
import com.delivery.carrinhodelivery.dto.AtualizarQuantidadeDTO;
import com.delivery.carrinhodelivery.entity.Carrinho;

import java.util.UUID;

public interface CarrinhoService {

    Carrinho buscarCarrinho(UUID idUsuario);
    Carrinho criarCarrinho(UUID idUsuario, Long idRestaurante);
    Carrinho adicionarItem(UUID idUsuario, AdicionarItemDTO dto);
    Carrinho atualizarQuantidade(UUID idUsuario, Long idItem, AtualizarQuantidadeDTO dto);
    Carrinho removerItem(UUID idUsuario, Long idItem);
    Carrinho esvaziarCarrinho(UUID idUsuario);
    Carrinho aplicarCupom(UUID idUsuario, String codigo);
    Carrinho removerCupom(UUID idUsuario);
    void excluirCarrinho(UUID idUsuario);

}
