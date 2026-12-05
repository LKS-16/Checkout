
package com.delivery.carrinhodelivery.client;

import com.delivery.carrinhodelivery.dto.ProdutoCatalogoDTO;
import com.delivery.carrinhodelivery.exception.CatalogoIndisponivelException;
import com.delivery.carrinhodelivery.exception.ProdutoNaoEncontradoException;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CatalogoClientImpl implements CatalogoClient {

    private final RestClient restClient;

    public CatalogoClientImpl() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8005")
                .build();
    }

    @Override
    public ProdutoCatalogoDTO buscarProduto(Long idProduto) {
        try {
            return restClient.get()
                    .uri("/api/produtos/{id}", idProduto)
                    .retrieve()
                    .body(ProdutoCatalogoDTO.class);

        } catch (HttpClientErrorException.NotFound ex) {
            throw new ProdutoNaoEncontradoException(
                    "Produto não encontrado no Catálogo!"
            );

        } catch (RestClientException ex) {
            throw new CatalogoIndisponivelException(
                    "Não foi possível consultar o serviço de Catálogo!"
            );
        }
    }
}
