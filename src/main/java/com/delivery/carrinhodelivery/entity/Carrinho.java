package com.delivery.carrinhodelivery.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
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
@Entity
@Table(
        name = "carrinhos",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_carrinho_usuario",
                        columnNames = "id_usuario"
                )
        }
)
public class Carrinho {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_carrinho")
    private UUID idCarrinho;

    @Column(name = "id_usuario", nullable = false)
    private UUID idUsuario;

    @Column(name = "id_restaurante", nullable = false)
    private Long idRestaurante;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao", nullable = false)
    private LocalDateTime dataAtualizacao;

        @Column(name = "codigo_cupom")
    private String codigoCupom;

    @Column(name = "desconto_centavos", columnDefinition = "bigint default 0")
    private Long descontoCentavos = 0L;

    @OneToMany(
            mappedBy = "carrinho",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ItemCarrinho> itens = new ArrayList<>();

        @JsonProperty("subtotal")
    @Transient
    public Long calcularSubtotal(){
        return itens.stream()
                .mapToLong(ItemCarrinho::calcularSubTotal)
                .sum();
    }

    @JsonProperty("total")
    @Transient
    public Long calcularTotal(){
        long desconto = descontoCentavos == null ? 0L : descontoCentavos;
        return Math.max(0L, calcularSubtotal() - desconto);
    }
}
