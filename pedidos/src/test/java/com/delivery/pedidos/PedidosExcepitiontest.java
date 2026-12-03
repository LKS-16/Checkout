package com.delivery.pedidos;
import com.delivery.pedidos.excepition.GlobalExcepition;
import com.delivery.pedidos.excepition.ErroResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;


public class PedidosExcepitiontest {
    private final GlobalExcepition handler = new GlobalExcepition();

    @Test
    void deveCriarRespostaDeErro() {
        ErroResponse erro = new ErroResponse(true, "Erro de teste");

        assertTrue(erro.isErro());
        assertEquals("Erro de teste", erro.getMensagem());
    }

    @Test
    void deveTratarErroDeValidacao() {
        IllegalArgumentException exception =
                new IllegalArgumentException("Pedido não encontrado.");

        ResponseEntity<ErroResponse> resposta =
                handler.tratarErroDeValidacao(exception);

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertTrue(resposta.getBody().isErro());
        assertEquals(
                "Pedido não encontrado.",
                resposta.getBody().getMensagem()
        );
    }

    @Test
    void deveTratarErroGeral() {
        Exception exception = new Exception("Erro interno de teste");

        ResponseEntity<ErroResponse> resposta =
                handler.tratarErroGeral(exception);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                resposta.getStatusCode()
        );
        assertNotNull(resposta.getBody());
        assertTrue(resposta.getBody().isErro());
        assertEquals(
                "Ocorreu um erro interno no servidor.",
                resposta.getBody().getMensagem()
        );
    }
}

