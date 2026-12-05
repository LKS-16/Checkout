
package com.delivery.carrinhodelivery.service.authservice;

import com.delivery.carrinhodelivery.client.AuthClient;
import com.delivery.carrinhodelivery.dto.auth.IntrospeccaoResponseDTO;
import com.delivery.carrinhodelivery.exception.AutenticacaoIndisponivelException;
import com.delivery.carrinhodelivery.exception.TokenInvalidoException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthClient authClient;

    public AuthService(AuthClient authClient) {
        this.authClient = authClient;
    }

    public IntrospeccaoResponseDTO validarToken(String token) {

        IntrospeccaoResponseDTO resposta = authClient.validarToken(token);

        if (resposta == null) {
            throw new AutenticacaoIndisponivelException(
                    "A API de Identidade retornou uma resposta vazia.",
                    new IllegalStateException("Resposta de validação vazia.")
            );
        }

        if (!resposta.ativo()) {
            throw new TokenInvalidoException(
                    "Token inválido, expirado ou sessão revogada."
            );
        }

        return resposta;
    }
}
