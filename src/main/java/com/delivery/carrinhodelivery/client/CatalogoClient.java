package com.delivery.carrinhodelivery.client;

import com.delivery.carrinhodelivery.dto.ProdutoCatalogoDTO;
import com.delivery.carrinhodelivery.dto.ValidarProdutoCatalogoRequest;

import java.util.List;

public interface CatalogoClient {

    List<ProdutoCatalogoDTO> validarProdutos(
            ValidarProdutoCatalogoRequest request
    );
}
