package br.edu.delivery.comum;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Valida o JWT consultando o serviço de Autenticação (Equipe 1).
 * Desligado por padrão (AUTH_HABILITADO=false) para desenvolver sem depender da Equipe 1.
 * Contrato assumido: GET {AUTH_URL} com header Authorization -> 2xx = token válido.
 */
@Component
public class AuthFilter extends OncePerRequestFilter {
    private final ServicoExterno externo;
    private final ObjectMapper mapper;
    private final boolean habilitado;
    private final String url;

    public AuthFilter(ServicoExterno externo, ObjectMapper mapper,
                      @Value("${integracao.auth.habilitado:false}") boolean habilitado,
                      @Value("${integracao.auth.url:}") String url) {
        this.externo = externo;
        this.mapper = mapper;
        this.habilitado = habilitado;
        this.url = url;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest r) {
        String p = r.getRequestURI();
        return !habilitado || p.startsWith("/swagger-ui") || p.startsWith("/v3/api-docs");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String token = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (token == null || !token.startsWith("Bearer ")) {
            escrever(res, HttpStatus.UNAUTHORIZED, "Token de autenticação ausente");
            return;
        }
        try {
            externo.chamar("autenticacao", HttpMethod.GET, url, null, Void.class);
        } catch (NegocioException e) {
            if (e.getStatus() == HttpStatus.SERVICE_UNAVAILABLE) {
                escrever(res, HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
            } else {
                escrever(res, HttpStatus.UNAUTHORIZED, "Token inválido ou expirado");
            }
            return;
        }
        chain.doFilter(req, res);
    }

    private void escrever(HttpServletResponse res, HttpStatus status, String msg) throws IOException {
        res.setStatus(status.value());
        res.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(res.getWriter(), ErroResponse.de(msg));
    }
}
