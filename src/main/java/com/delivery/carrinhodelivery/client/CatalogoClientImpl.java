
package com.delivery.carrinhodelivery.client;

import com.delivery.carrinhodelivery.dto.ProdutoCatalogoDTO;
import com.delivery.carrinhodelivery.dto.ValidarProdutoCatalogoRequest;
import com.delivery.carrinhodelivery.exception.CatalogoIndisponivelException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class CatalogoClientImpl implements CatalogoClient {

    private final RestClient restClient;

    public CatalogoClientImpl(
            @Value("${catalogo.url}") String catalogoUrl
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(catalogoUrl)
                .build();
    }

    @Override
    public List<ProdutoCatalogoDTO> validarProdutos(
            ValidarProdutoCatalogoRequest request
    ) {
        try {
            List<ProdutoCatalogoDTO> resposta = restClient.post()
                    .uri("/api/produtos/validacao")
                    .body(request)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ProdutoCatalogoDTO>>() {});

            if (resposta == null) {
                throw new CatalogoIndisponivelException(
                        "O Catálogo retornou uma resposta vazia!"
                );
            }

            return resposta;

        } catch (RestClientException ex) {
            throw new CatalogoIndisponivelException(
                    "Não foi possível consultar o serviço de Catálogo!"
            );
        }
    }
}
