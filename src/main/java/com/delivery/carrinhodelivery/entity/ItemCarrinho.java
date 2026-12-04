package com.delivery.carrinhodelivery.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemCarrinho {
    private Long idItem;
    private Long idProduto;

    private String nomeProduto;

    private Long precoUnitarioCentavos;

    private Integer quantidade;

    public Long calcularSubTotal(){
        return Math.multiplyExact(
                precoUnitarioCentavos,
                quantidade.longValue());
    }

}
