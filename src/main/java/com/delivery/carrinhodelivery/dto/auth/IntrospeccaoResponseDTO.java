package com.delivery.carrinhodelivery.dto.auth;

public record IntrospeccaoResponseDTO(
        boolean active, //informa se o token é válido e a sessão está ativa
        String sub, // identifica o usuário
        String jti, // identifica o token
        String role  // informa o perfil do usuário
) {}
