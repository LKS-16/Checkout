package com.delivery.carrinhodelivery.dto;

import java.util.List;

public record ValidarProdutoCatalogoRequest(
        Long restauranteId,
        List<ItemValidacaoCatalogoDTO> itens
) {
}
