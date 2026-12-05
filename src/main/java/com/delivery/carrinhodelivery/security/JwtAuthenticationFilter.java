
package com.delivery.carrinhodelivery.security;

import com.delivery.carrinhodelivery.dto.auth.IntrospeccaoResponseDTO;
import com.delivery.carrinhodelivery.exception.AutenticacaoIndisponivelException;
import com.delivery.carrinhodelivery.exception.TokenInvalidoException;
import com.delivery.carrinhodelivery.service.authservice.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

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
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            IntrospeccaoResponseDTO dados =
                    authService.validarToken(token);

            var autenticacao =
                    new UsernamePasswordAuthenticationToken(
                            dados.contaId(),
                            null,
                            List.of()
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(autenticacao);

        } catch (TokenInvalidoException ex) {
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;

        } catch (AutenticacaoIndisponivelException ex) {
            SecurityContextHolder.clearContext();

            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(
                    "{\"erro\":true,\"mensagem\":\"Serviço de autenticação indisponível.\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
