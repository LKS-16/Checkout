package com.delivery.pedidos.service.implementation;

import com.delivery.pedidos.client.CarrinhoClient;
import com.delivery.pedidos.client.PagamentoClient;
import com.delivery.pedidos.dto.*;
import com.delivery.pedidos.entity.ItemPedido;
import com.delivery.pedidos.entity.Pedido;
import com.delivery.pedidos.exception.*;
import com.delivery.pedidos.repository.PedidoRepository;
import com.delivery.pedidos.service.PedidoService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

@Service
public class PedidoServiceImpl implements PedidoService {

    private static final Logger log = LoggerFactory.getLogger(PedidoServiceImpl.class);

    private static final String PENDENTE = "pendente_pagamento";
    private static final String PAGO = "pago";
    private static final String RECUSADO = "pagamento_recusado";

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
                .orElseThrow(PedidoNaoEncontradoException::new);

        if (!pedido.getClienteId().equals(clienteId)) {
            throw new AccessDeniedException(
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

        validarDadosDePagamento(dto);

        CarrinhoResponseDTO carrinho = buscarCarrinho(token);

        if (carrinho == null || carrinho.itens() == null || carrinho.itens().isEmpty()) {
            throw new NegocioException("O carrinho está vazio!");
        }

        if (carrinho.total() == null || carrinho.total() <= 0) {
            throw new NegocioException("O valor total do carrinho é inválido!");
        }

        Pedido pedido = new Pedido();

        pedido.setClienteId(clienteId);
        pedido.setRestauranteId(String.valueOf(carrinho.idRestaurante()));
        pedido.setValorTotalCentavos(carrinho.total());
        pedido.setStatus(PENDENTE);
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

        CheckoutResponseDTO resposta = pagar(pedido, dto, token);

        if (PAGO.equals(resposta.status())) {
            limparCarrinho(token);
        }

        return resposta;
    }

    @Override
    public CheckoutResponseDTO tentarPagamento(
            UUID pedidoId,
            CheckoutRequestDTO dto,
            String clienteId,
            String token) {

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(PedidoNaoEncontradoException::new);

        if (!pedido.getClienteId().equals(clienteId)) {
            throw new AccessDeniedException(
                    "Você não tem permissão para pagar este pedido."
            );
        }

        if (!PENDENTE.equals(pedido.getStatus())) {
            throw new NegocioException(
                    "Somente pedidos com pagamento pendente podem ser pagos novamente."
            );
        }

        validarDadosDePagamento(dto);

        return pagar(pedido, dto, token);
    }

    private void validarDadosDePagamento(CheckoutRequestDTO dto) {

        if (dto == null || dto.metodo() == null ||
                (!dto.metodo().equals("pix") &&
                        !dto.metodo().equals("cartao_credito"))) {
            throw new RequisicaoInvalidaException(
                    "Método de pagamento inválido! Use pix ou cartao_credito."
            );
        }

        if ("cartao_credito".equals(dto.metodo()) && dto.cartao() == null) {
            throw new RequisicaoInvalidaException("Os dados do cartão são obrigatórios!");
        }
    }

    /**
     * O pedido pago já guardou os itens: o carrinho é apagado para o cliente poder
     * comprar em outro restaurante. Se o Carrinho falhar, o pedido continua pago e o
     * cliente ainda pode apagar com DELETE /carrinhos.
     */
    private void limparCarrinho(String token) {
        try {
            carrinhoClient.excluirCarrinho(token);
        } catch (RestClientException ex) {
            log.warn("Pedido pago, mas não foi possível apagar o carrinho: {}", ex.getMessage());
        }
    }

    private CarrinhoResponseDTO buscarCarrinho(String token) {
        try {
            return carrinhoClient.buscarCarrinho(token);

        } catch (HttpClientErrorException.NotFound ex) {
            throw new NegocioException("O carrinho está vazio!");

        } catch (HttpClientErrorException ex) {
            throw new NegocioException(
                    "O Carrinho recusou a consulta: " + mensagemDoErro(ex)
            );

        } catch (HttpServerErrorException | ResourceAccessException ex) {
            throw new ServicoIndisponivelException(
                    "O serviço de Carrinho está indisponível. Tente de novo em instantes.", ex
            );
        }
    }

    /**
     * Cobra o pedido no Financeiro (Eq. 5) e atualiza o status.
     *
     * Falha temporária (5xx, timeout): o pedido continua pendente_pagamento e a resposta
     * mostra isso; o cliente tenta de novo em POST /pedidos/{id}/pagamento.
     * Erro definitivo (4xx): vira um erro com a mensagem do Financeiro, nunca é engolido.
     */
    private CheckoutResponseDTO pagar(Pedido pedido, CheckoutRequestDTO dto, String token) {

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

        PagamentoResponseDTO pagamentoResponse;

        try {
            pagamentoResponse = pagamentoClient.realizarPagamento(
                    pagamentoRequest,
                    token,
                    chaveDeIdempotencia(pedido, dto)
            );

        } catch (HttpClientErrorException.Conflict ex) {

            String codigo = campoDoErro(ex, "codigo");

            if ("PAGAMENTO_RECUSADO".equals(codigo)) {
                pedido.setStatus(RECUSADO);
                pedidoRepository.save(pedido);
                throw new PagamentoRecusadoException(
                        "Pagamento recusado pela instituição financeira."
                );
            }

            if ("PEDIDO_JA_PAGO".equals(codigo)) {
                // Um pagamento anterior foi aprovado (ex.: a resposta se perdeu no caminho).
                pedido.setStatus(PAGO);
                pedidoRepository.save(pedido);
                return resposta(pedido);
            }

            throw new NegocioException(mensagemDoErro(ex));

        } catch (HttpClientErrorException ex) {
            throw new NegocioException(
                    "A API de Pagamentos não conseguiu processar o pedido: " + mensagemDoErro(ex)
            );

        } catch (HttpServerErrorException | ResourceAccessException ex) {
            return resposta(pedido);
        }

        if (pagamentoResponse == null) {
            return resposta(pedido);
        }

        if ("aprovado".equalsIgnoreCase(pagamentoResponse.status())) {
            pedido.setStatus(PAGO);
            pedidoRepository.save(pedido);
            return resposta(pedido);
        }

        throw new NegocioException(
                "Status de pagamento inesperado: " + pagamentoResponse.status()
        );
    }

    /**
     * A mesma tentativa (mesmo pedido, método e cartão) repete a chave, então um reenvio
     * depois de timeout não cobra duas vezes. Uma tentativa diferente (trocou de Pix para
     * cartão, ou de cartão) gera outra chave: com a chave antiga o Financeiro responderia
     * 422 IDEMPOTENCY_KEY_REUTILIZADA. Só entram os 4 últimos dígitos e a validade.
     */
    private static String chaveDeIdempotencia(Pedido pedido, CheckoutRequestDTO dto) {

        String cartao = "";

        if (dto.cartao() != null) {
            String numero = dto.cartao().numero() == null ? "" : dto.cartao().numero();
            String finalDoCartao = numero.length() > 4 ? numero.substring(numero.length() - 4) : numero;
            cartao = finalDoCartao + "|" + dto.cartao().validade();
        }

        UUID tentativa = UUID.nameUUIDFromBytes(
                (dto.metodo() + "|" + cartao).getBytes(StandardCharsets.UTF_8)
        );

        return "pedido-" + pedido.getId() + "-" + tentativa;
    }

    private CheckoutResponseDTO resposta(Pedido pedido) {
        return new CheckoutResponseDTO(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getValorTotalCentavos()
        );
    }

    private String mensagemDoErro(RestClientResponseException ex) {
        String mensagem = campoDoErro(ex, "mensagem");
        return mensagem.isBlank() ? "HTTP " + ex.getStatusCode().value() : mensagem;
    }

    private String campoDoErro(RestClientResponseException ex, String campo) {
        try {
            JsonNode erro = objectMapper.readTree(ex.getResponseBodyAsString());
            return erro == null ? "" : erro.path(campo).asText("");
        } catch (Exception jsonEx) {
            return "";
        }
    }
}
