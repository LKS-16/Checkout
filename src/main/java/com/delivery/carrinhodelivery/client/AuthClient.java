
package com.delivery.carrinhodelivery.client;

import com.delivery.carrinhodelivery.dto.auth.IntrospeccaoResponseDTO;
import com.delivery.carrinhodelivery.exception.AutenticacaoIndisponivelException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AuthClient {

    private final RestClient restClient;
    private final String serviceToken;

    public AuthClient(
            @Value("${auth.url}") String authUrl,
            @Value("${auth.service-token:}") String serviceToken
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(authUrl)
                .build();

        this.serviceToken = serviceToken;
    }

    public IntrospeccaoResponseDTO introspeccionar(String token) {
        try {
            return restClient.post()
                    .uri("/v1/oauth/introspeccao")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new IntrospeccaoRequest(token))
                    .retrieve()
                    .body(IntrospeccaoResponseDTO.class);

        } catch (RestClientException ex) {
            throw new AutenticacaoIndisponivelException(
                    "Não foi possível validar o token na API de Autenticação.",
                    ex
            );
        }
    }

    private record IntrospeccaoRequest(String token) {}
}
