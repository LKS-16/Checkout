
package com.delivery.carrinhodelivery.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class UsuarioAutenticado {

    public static UUID obterIdUsuario() {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null || !autenticacao.isAuthenticated()) {
            throw new IllegalStateException(
                    "Nenhum usuário autenticado foi encontrado."
            );
        }

        return UUID.fromString(autenticacao.getName());
    }
}
