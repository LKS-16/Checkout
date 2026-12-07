package com.delivery.pedidos.client;

import com.delivery.pedidos.dto.PagamentoRequestDTO;
import com.delivery.pedidos.dto.PagamentoResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PagamentoClient {

    private final RestClient restClient;

    public PagamentoClient(
            @Value("${pagamentos.url}") String pagamentosUrl
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(pagamentosUrl)
                .build();
    }

    public PagamentoResponseDTO realizarPagamento(
            PagamentoRequestDTO requisicao,
            String token,
            String idempotencyKey
    ) {
        return restClient.post()
                .uri("/v1/pagamentos")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header("Idempotency-Key", idempotencyKey)
                .body(requisicao)
                .retrieve()
                .body(PagamentoResponseDTO.class);
    }
}