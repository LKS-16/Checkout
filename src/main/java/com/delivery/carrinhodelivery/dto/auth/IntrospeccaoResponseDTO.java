package com.delivery.carrinhodelivery.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;

public record IntrospeccaoResponseDTO(
        boolean ativo,

        @JsonProperty("conta_id")
        String contaId,

        String role,

        String jti,

        List<String> permissoes
) {}
