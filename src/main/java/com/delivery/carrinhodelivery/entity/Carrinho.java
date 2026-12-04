package com.delivery.carrinhodelivery.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class Carrinho {

    private UUID idCarrinho;
    private UUID idUsuario;
    private Long idRestaurante;

    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    private List<ItemCarrinho> itens = new ArrayList<>();

    @JsonProperty("subtotal")
    public Long calcularSubtotal(){
        return itens.stream()
                .mapToLong(ItemCarrinho::calcularSubTotal)
                .sum();
    }
}
