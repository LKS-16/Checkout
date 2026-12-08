package com.delivery.pedidos.client;

import com.delivery.pedidos.dto.CarrinhoResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CarrinhoClient {

    private final RestClient restClient;

    public CarrinhoClient(
            @Value("${carrinho.url}") String carrinhoUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(carrinhoUrl)
                .build();
    }

    public CarrinhoResponseDTO buscarCarrinho(String token) {

        return restClient.get()
                .uri("/carrinhos")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(CarrinhoResponseDTO.class);
    }

    public void excluirCarrinho(String token) {

        restClient.delete()
                .uri("/carrinhos")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .toBodilessEntity();
    }
}
