package com.delivery.carrinhodelivery.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record ProdutoCatalogoDTO(

        @JsonProperty("itemId")
        Long idProduto,

        Boolean existe,

        Boolean disponivel,

        @JsonProperty("preco")
        Long precoCentavos,

        Long restauranteId,

        String nome
) {}
