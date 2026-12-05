package com.delivery.carrinhodelivery.client;

import com.delivery.carrinhodelivery.dto.ValidacaoCupomDTO;

public interface PromocoesClient {
    ValidacaoCupomDTO validarCupom(String codigo, Long subtotalCentavos);
}