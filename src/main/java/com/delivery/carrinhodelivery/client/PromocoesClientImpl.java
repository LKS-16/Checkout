package com.delivery.carrinhodelivery.client;

import com.delivery.carrinhodelivery.dto.ValidacaoCupomDTO;
import com.delivery.carrinhodelivery.dto.ValidarCupomRequestDTO;
import com.delivery.carrinhodelivery.exception.PromocoesIndisponivelException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PromocoesClientImpl implements PromocoesClient {

    private final RestClient restClient;

    public PromocoesClientImpl(@Value("${promocoes.url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    @Override
    public ValidacaoCupomDTO validarCupom(String codigo, Long subtotalCentavos) {
        try {
            return restClient.post()
                    .uri("/cupons/validar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ValidarCupomRequestDTO(codigo, subtotalCentavos))
                    .retrieve()
                    .body(ValidacaoCupomDTO.class);
        } catch (RestClientException ex) {
            throw new PromocoesIndisponivelException(
                    "Não foi possível consultar o serviço de Promoções!");
        }
    }
}