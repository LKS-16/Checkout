package com.delivery.pedidos.security;

import com.delivery.pedidos.exception.AutenticacaoIndisponivelException;
import com.delivery.pedidos.exception.TokenInvalidoException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AuthService authService;

    public JwtAuthenticationFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);

        if (token.isBlank()) {
            SecurityContextHolder.clearContext();
            RespostaDeErro.escrever(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Token de acesso vazio.");
            return;
        }

        try {
            IntrospeccaoResponseDTO dados = authService.validarToken(token);

            var autenticacao = new UsernamePasswordAuthenticationToken(
                    dados.contaId(),
                    null,
                    List.of()
            );

            SecurityContextHolder.getContext()
                    .setAuthentication(autenticacao);

        } catch (TokenInvalidoException ex) {
            SecurityContextHolder.clearContext();
            // sendError encaminhava para /error, que a segurança barrava: o cliente via 403.
            RespostaDeErro.escrever(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Token inválido, expirado ou sessão revogada.");
            return;

        } catch (AutenticacaoIndisponivelException ex) {
            SecurityContextHolder.clearContext();
            RespostaDeErro.escrever(response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Serviço de autenticação indisponível.");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
