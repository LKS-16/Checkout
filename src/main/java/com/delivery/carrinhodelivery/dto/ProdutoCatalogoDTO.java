package com.delivery.carrinhodelivery.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record ProdutoCatalogoDTO(

        @JsonProperty("id")
        Long idProduto,

        String nome,

        @JsonProperty("preco")
        Long precoCentavos,

        Boolean disponivel,

        Long restauranteId
) {}
