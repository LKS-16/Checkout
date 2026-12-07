package com.delivery.pedidos.security;

import com.delivery.pedidos.exception.AutenticacaoIndisponivelException;
import com.delivery.pedidos.exception.TokenInvalidoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class AuthClient {

    private final RestClient restClient;

    public AuthClient(@Value("${auth.url}") String authUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(authUrl)
                .build();
    }

    public IntrospeccaoResponseDTO validarToken(String token) {
        try {
            return restClient.post()
                    .uri("/v1/tokens/validar")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(IntrospeccaoResponseDTO.class);

        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new TokenInvalidoException(
                    "Token inválido, expirado ou revogado."
            );

        } catch (RestClientException ex) {
            throw new AutenticacaoIndisponivelException(
                    "Não foi possível validar o token na API de Identidade.",
                    ex
            );
        }
    }
}
