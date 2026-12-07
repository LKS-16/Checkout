package com.delivery.pedidos.service.implementation;

import com.delivery.pedidos.client.CarrinhoClient;
import com.delivery.pedidos.client.PagamentoClient;
import com.delivery.pedidos.dto.*;
import com.delivery.pedidos.entity.ItemPedido;
import com.delivery.pedidos.entity.Pedido;
import com.delivery.pedidos.repository.PedidoRepository;
import com.delivery.pedidos.service.PedidoService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;

    private final CarrinhoClient carrinhoClient;
    private final PagamentoClient pagamentoClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public PedidoServiceImpl(
            PedidoRepository pedidoRepository,
            CarrinhoClient carrinhoClient,
            PagamentoClient pagamentoClient
    ) {
        this.pedidoRepository = pedidoRepository;
        this.carrinhoClient = carrinhoClient;
        this.pagamentoClient = pagamentoClient;
    }

    @Override
    public PedidoResponseDTO buscarPorId(UUID id, String clienteId) {

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado!"));

        if (!pedido.getClienteId().equals(clienteId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Você não tem permissão para consultar este pedido."
            );
        }

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getClienteId(),
                pedido.getRestauranteId(),
                pedido.getValorTotalCentavos(),
                pedido.getStatus()
        );
    }

    @Override
    public CheckoutResponseDTO realizarCheckout(
            CheckoutRequestDTO dto,
            String clienteId,
            String token) {

        if (dto.metodo() == null ||
                (!dto.metodo().equals("pix") &&
                        !dto.metodo().equals("cartao_credito"))) {
            throw new RuntimeException("Método de pagamento inválido!");
        }

        if ("cartao_credito".equals(dto.metodo()) && dto.cartao() == null) {
            throw new RuntimeException("Os dados do cartão são obrigatórios!");
        }

        CarrinhoResponseDTO carrinho = carrinhoClient.buscarCarrinho(token);

        if (carrinho == null || carrinho.itens() == null || carrinho.itens().isEmpty()) {
            throw new RuntimeException("O carrinho está vazio!");
        }

        if (carrinho.total() == null || carrinho.total() <= 0) {
            throw new RuntimeException("O valor total do carrinho é inválido!");
        }

        Pedido pedido = new Pedido();

        pedido.setClienteId(clienteId);
        pedido.setRestauranteId(String.valueOf(carrinho.idRestaurante()));
        pedido.setValorTotalCentavos(carrinho.total());
        pedido.setStatus("pendente_pagamento");
        pedido.setCriadoEm(LocalDateTime.now());
        pedido.setItens(new ArrayList<>());

        for (ItemCarrinhoResponseDTO itemCarrinho : carrinho.itens()) {

            ItemPedido itemPedido = new ItemPedido();

            itemPedido.setIdProduto(itemCarrinho.idProduto());
            itemPedido.setNomeProduto(itemCarrinho.nomeProduto());
            itemPedido.setPrecoUnitarioCentavos(itemCarrinho.precoUnitarioCentavos());
            itemPedido.setQuantidade(itemCarrinho.quantidade());
            itemPedido.setPedido(pedido);

            pedido.getItens().add(itemPedido);
        }

        pedido = pedidoRepository.save(pedido);

        PagamentoRequestDTO.CartaoDTO cartao = null;

        if (dto.cartao() != null) {
            cartao = new PagamentoRequestDTO.CartaoDTO(
                    dto.cartao().numero(),
                    dto.cartao().titular(),
                    dto.cartao().validade(),
                    dto.cartao().cvv()
            );
        }

        PagamentoRequestDTO pagamentoRequest = new PagamentoRequestDTO(
                pedido.getId().toString(),
                dto.metodo(),
                cartao
        );

        String idempotencyKey = "checkout-" + pedido.getId() + "-tentativa-1";

        PagamentoResponseDTO pagamentoResponse;

        try {
            pagamentoResponse = pagamentoClient.realizarPagamento(
                    pagamentoRequest,
                    token,
                    idempotencyKey
            );

        } catch (HttpClientErrorException.Conflict ex) {

            try {
                JsonNode erro = objectMapper.readTree(ex.getResponseBodyAsString());

                String codigo = erro.path("codigo").asText();

                if ("PAGAMENTO_RECUSADO".equals(codigo)) {
                    pedido.setStatus("pagamento_recusado");
                    pedidoRepository.save(pedido);

                    throw new RuntimeException(
                            "Pagamento recusado pela instituição financeira."
                    );
                }

            } catch (JsonProcessingException jsonEx) {
                throw new RuntimeException(
                        "Não foi possível interpretar a resposta da API de Pagamentos."
                );
            }

            throw ex;

        } catch (HttpClientErrorException.UnprocessableEntity ex) {

            throw new RuntimeException(
                    "A API de Pagamentos não conseguiu processar o pedido: "
                            + ex.getResponseBodyAsString()
            );
        }

        catch (HttpServerErrorException.ServiceUnavailable ex) {
            return new CheckoutResponseDTO(
                    pedido.getId(),
                    pedido.getStatus(),
                    pedido.getValorTotalCentavos()
            );
        }

        if (pagamentoResponse == null) {
            throw new RuntimeException("A API de Pagamentos não retornou uma resposta.");
        }

        if ("aprovado".equalsIgnoreCase(pagamentoResponse.status())) {
            pedido.setStatus("pago");
        } else {
            throw new RuntimeException(
                    "Status de pagamento inesperado: " + pagamentoResponse.status()
            );
        }

        pedidoRepository.save(pedido);

        return new CheckoutResponseDTO(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getValorTotalCentavos()
        );
    }

    @Override
    public CheckoutResponseDTO tentarPagamento(
            UUID pedidoId,
            CheckoutRequestDTO dto,
            String clienteId,
            String token) {

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado!"));

        if (!pedido.getClienteId().equals(clienteId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Você não tem permissão para pagar este pedido."
            );
        }

        if (!"pendente_pagamento".equals(pedido.getStatus())) {
            throw new RuntimeException(
                    "Somente pedidos com pagamento pendente podem ser pagos novamente."
            );
        }

        if (dto.metodo() == null ||
                (!dto.metodo().equals("pix") &&
                        !dto.metodo().equals("cartao_credito"))) {
            throw new RuntimeException("Método de pagamento inválido!");
        }

        if ("cartao_credito".equals(dto.metodo()) && dto.cartao() == null) {
            throw new RuntimeException("Os dados do cartão são obrigatórios!");
        }

        PagamentoRequestDTO.CartaoDTO cartao = null;

        if (dto.cartao() != null) {
            cartao = new PagamentoRequestDTO.CartaoDTO(
                    dto.cartao().numero(),
                    dto.cartao().titular(),
                    dto.cartao().validade(),
                    dto.cartao().cvv()
            );
        }

        PagamentoRequestDTO pagamentoRequest = new PagamentoRequestDTO(
                pedido.getId().toString(),
                dto.metodo(),
                cartao
        );

        String idempotencyKey =
                "checkout-" + pedido.getId() + "-tentativa-1";

        PagamentoResponseDTO pagamentoResponse;

        try {
            pagamentoResponse = pagamentoClient.realizarPagamento(
                    pagamentoRequest,
                    token,
                    idempotencyKey
            );

        } catch (HttpClientErrorException.Conflict ex) {

            try {
                JsonNode erro = objectMapper.readTree(ex.getResponseBodyAsString());

                if ("PAGAMENTO_RECUSADO".equals(erro.path("codigo").asText())) {
                    pedido.setStatus("pagamento_recusado");
                    pedidoRepository.save(pedido);

                    throw new RuntimeException(
                            "Pagamento recusado pela instituição financeira."
                    );
                }

            } catch (JsonProcessingException jsonEx) {
                throw new RuntimeException(
                        "Não foi possível interpretar a resposta da API de Pagamentos."
                );
            }

            throw ex;

        } catch (HttpClientErrorException.UnprocessableEntity ex) {
            return new CheckoutResponseDTO(
                    pedido.getId(),
                    pedido.getStatus(),
                    pedido.getValorTotalCentavos()
            );

        } catch (HttpServerErrorException.ServiceUnavailable ex) {
            throw new RuntimeException(
                    "A API de Pagamentos está temporariamente indisponível."
            );
        }

        if (pagamentoResponse == null ||
                !"aprovado".equalsIgnoreCase(pagamentoResponse.status())) {
            throw new RuntimeException("Pagamento não foi aprovado.");
        }

        pedido.setStatus("pago");
        pedidoRepository.save(pedido);

        return new CheckoutResponseDTO(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getValorTotalCentavos()
        );
    }
}
