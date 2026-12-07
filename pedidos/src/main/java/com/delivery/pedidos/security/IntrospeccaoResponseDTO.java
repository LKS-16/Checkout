package com.delivery.pedidos.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record IntrospeccaoResponseDTO(
        boolean ativo,

        @JsonProperty("conta_id")
        String contaId,

        String role,

        String jti,

        List<String> permissoes
) {}
