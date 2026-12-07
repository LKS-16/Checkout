package com.delivery.promocoesdelivery.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cupons")
@Getter
@Setter
@NoArgsConstructor
public class Cupom {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String codigo;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TipoDesconto tipo;
    /** PERCENTUAL: 1..100 | FIXO: centavos */
    private long valor;
    private long valorMinimoCentavos;
    private Instant validade;
    private Integer usosMaximos;
    private int usosAtuais;
    private boolean ativo = true;

    public long calcularDesconto(long subtotalCentavos) {
        long d = tipo == TipoDesconto.PERCENTUAL
                ? subtotalCentavos * valor / 100
                : valor;
        return Math.min(d, subtotalCentavos);
    }

    /** @return motivo pelo qual o cupom não pode ser usado, ou null se está válido */
    public String motivoInvalido(long subtotalCentavos) {
        if (!ativo) return "Cupom inativo";
        if (validade != null && validade.isBefore(Instant.now())) return "Cupom expirado";
        if (usosMaximos != null && usosAtuais >= usosMaximos) return "Cupom esgotado";
        if (subtotalCentavos < valorMinimoCentavos) return "Subtotal abaixo do mínimo exigido para este cupom";
        return null;
    }
}
