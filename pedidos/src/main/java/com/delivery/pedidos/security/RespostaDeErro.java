package com.delivery.pedidos.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Escreve o erro em JSON direto na resposta, para os casos que acontecem antes do controller. */
final class RespostaDeErro {

    private RespostaDeErro() {
    }

    static void escrever(HttpServletResponse response, int status, String mensagem) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"erro\":true,\"mensagem\":\"" + mensagem + "\"}");
    }
}
