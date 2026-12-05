package com.delivery.promocoesdelivery.dto;

import com.delivery.promocoesdelivery.entity.Cupom;
import com.delivery.promocoesdelivery.entity.TipoDesconto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;

public final class Dtos {
    private Dtos() {}

    public record CupomRequest(
            @NotBlank String codigo,
            @NotNull TipoDesconto tipo,
            @Positive long valor,
            @PositiveOrZero long valorMinimoCentavos,
            Instant validade,
            @Positive Integer usosMaximos,
            Boolean ativo) {}

    public record CupomResponse(Long id, String codigo, TipoDesconto tipo, long valor, long valorMinimoCentavos,
                                Instant validade, Integer usosMaximos, int usosAtuais, boolean ativo) {
        public static CupomResponse de(Cupom c) {
            return new CupomResponse(c.getId(), c.getCodigo(), c.getTipo(), c.getValor(), c.getValorMinimoCentavos(),
                    c.getValidade(), c.getUsosMaximos(), c.getUsosAtuais(), c.isAtivo());
        }
    }

    public record ValidarRequest(@NotBlank String codigo, @PositiveOrZero long subtotalCentavos) {}

    public record ConsumirRequest(@PositiveOrZero long subtotalCentavos) {}

    public record ValidacaoResponse(boolean valido, long descontoCentavos, String mensagem) {}
}
