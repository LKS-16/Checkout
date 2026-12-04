package com.delivery.carrinhodelivery.service.implementation;

import com.delivery.carrinhodelivery.client.CatalogoClient;
import com.delivery.carrinhodelivery.dto.AdicionarItemDTO;
import com.delivery.carrinhodelivery.dto.AtualizarQuantidadeDTO;
import com.delivery.carrinhodelivery.dto.ProdutoCatalogoDTO;
import com.delivery.carrinhodelivery.entity.Carrinho;
import com.delivery.carrinhodelivery.entity.ItemCarrinho;
import com.delivery.carrinhodelivery.exception.*;
import com.delivery.carrinhodelivery.repository.CarrinhoRepository;
import com.delivery.carrinhodelivery.service.CarrinhoService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CarrinhoServiceImpl implements CarrinhoService {

    private final AtomicLong proximoIdItem = new AtomicLong(1L);

    private final CarrinhoRepository carrinhoRepository;
    private final CatalogoClient catalogoClient;

    public CarrinhoServiceImpl(
            CarrinhoRepository carrinhoRepository,
            CatalogoClient catalogoClient) {

        this.carrinhoRepository = carrinhoRepository;
        this.catalogoClient = catalogoClient;
    }

    @Override
    public Carrinho buscarCarrinho(UUID idUsuario) {

        if (idUsuario == null) {
            throw new IllegalArgumentException(
                    "O ID do usuário é obrigatório!"
            );
        }

        return carrinhoRepository.buscarPorUsuario(idUsuario)
                .orElseThrow(() -> new CarrinhoNaoEncontradoException(
                        "Carrinho não encontrado!"
                ));
    }

    @Override
    public Carrinho criarCarrinho(UUID idUsuario, Long idRestaurante) {

        if (carrinhoRepository.existePorUsuario(idUsuario)) {
            throw new CarrinhoJaExisteException(
                    "Usuário já possui um carrinho!"
            );
        }

        if (idUsuario == null) {
            throw new IllegalArgumentException(
                    "O ID do usuário é obrigatório!"
            );
        }

        if (idRestaurante == null || idRestaurante <= 0) {
            throw new IllegalArgumentException(
                    "O ID do restaurante é obrigatório e deve ser positivo!"
            );
        }

        Carrinho carrinho = new Carrinho();

        carrinho.setIdCarrinho(UUID.randomUUID());
        carrinho.setIdUsuario(idUsuario);
        carrinho.setIdRestaurante(idRestaurante);

        LocalDateTime agora = LocalDateTime.now();
        carrinho.setDataCriacao(agora);
        carrinho.setDataAtualizacao(agora);

        carrinho.setItens(new ArrayList<>());

        return carrinhoRepository.salvar(carrinho);
    }

    @Override
    public Carrinho adicionarItem(UUID idUsuario, AdicionarItemDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Os dados do item são obrigatórios!"
            );
        }

        if (dto.idProduto() == null || dto.idProduto() <= 0) {
            throw new IllegalArgumentException(
                    "O ID do produto deve ser positivo!"
            );
        }

        if (dto.quantidade() == null || dto.quantidade() <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero!"
            );
        }

        Carrinho carrinho = buscarCarrinho(idUsuario);

        ProdutoCatalogoDTO produto = catalogoClient.buscarProduto(dto.idProduto());

        if (produto == null) {
            throw new ProdutoNaoEncontradoException(
                    "Produto não encontrado no Catálogo!"
            );
        }

        if (!Boolean.TRUE.equals(produto.disponivel())) {
            throw new IllegalArgumentException(
                    "O produto não está disponível!"
            );
        }

        if (produto.restauranteId() == null ||
                !produto.restauranteId().equals(carrinho.getIdRestaurante())) {

            throw new IllegalArgumentException(
                    "O produto pertence a outro restaurante!"
            );
        }

        if (produto.idProduto() == null ||
                !produto.idProduto().equals(dto.idProduto())) {

            throw new CatalogoIndisponivelException(
                    "Resposta do Catalogo inválida!"
            );
        }

        if (produto.nome() == null || produto.nome().isBlank()) {
            throw new CatalogoIndisponivelException(
                    "O Catálogo retornou um nome de produto inválido!"
            );
        }

        if (produto.precoCentavos() == null ||
                produto.precoCentavos() <= 0) {

            throw new CatalogoIndisponivelException(
                    "O Catálogo retornou um preço inválido!"
            );
        }

        ItemCarrinho itemExistente = carrinho.getItens().stream()
                .filter(item -> item.getIdProduto().equals(dto.idProduto()))
                .findFirst()
                .orElse(null);

        if (itemExistente != null) {
            itemExistente.setPrecoUnitarioCentavos(produto.precoCentavos());
            itemExistente.setNomeProduto(produto.nome());
            itemExistente.setQuantidade(
                    Math.addExact(itemExistente.getQuantidade(), dto.quantidade())
            );
        } else {

            ItemCarrinho novoItem = new ItemCarrinho();

            novoItem.setIdItem(proximoIdItem.getAndIncrement());
            novoItem.setIdProduto(produto.idProduto());
            novoItem.setNomeProduto(produto.nome());
            novoItem.setPrecoUnitarioCentavos(produto.precoCentavos());
            novoItem.setQuantidade(dto.quantidade());

            carrinho.getItens().add(novoItem);
        }

        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.salvar(carrinho);
    }

    @Override
    public Carrinho atualizarQuantidade(
            UUID idUsuario,
            Long idItem,
            AtualizarQuantidadeDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Os dados da quantidade são obrigatórios!"
            );
        }

        if (dto.quantidade() == null || dto.quantidade() <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero!"
            );
        }

        if (idItem == null || idItem <= 0) {
            throw new IllegalArgumentException(
                    "O ID do item deve ser positivo!"
            );
        }

        Carrinho carrinho = buscarCarrinho(idUsuario);

        ItemCarrinho item = carrinho.getItens().stream()
                .filter(i -> i.getIdItem().equals(idItem))
                .findFirst()
                .orElseThrow(() -> new ItemNaoEncontradoException(
                        "Item não encontrado no carrinho!"
                ));


        item.setQuantidade(dto.quantidade());

        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.salvar(carrinho);
    }

    @Override
    public Carrinho removerItem(UUID idUsuario, Long idItem) {

        if (idItem == null || idItem <= 0) {
            throw new IllegalArgumentException(
                    "O ID do item deve ser positivo!"
            );
        }

        Carrinho carrinho = buscarCarrinho(idUsuario);

        ItemCarrinho item = carrinho.getItens().stream()
                .filter(i -> i.getIdItem().equals(idItem))
                .findFirst()
                .orElseThrow(() -> new ItemNaoEncontradoException(
                        "Item não  encontrado no carrinho!"
                ));

        carrinho.getItens().remove(item);

        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.salvar(carrinho);
    }

    @Override
    public Carrinho esvaziarCarrinho(UUID idUsuario) {

        Carrinho carrinho = buscarCarrinho(idUsuario);

        carrinho.getItens().clear();
        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.salvar(carrinho);
    }
}
