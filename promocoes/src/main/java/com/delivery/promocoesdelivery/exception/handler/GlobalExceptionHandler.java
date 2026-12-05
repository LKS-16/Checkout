package com.delivery.promocoesdelivery.exception.handler;

import com.delivery.promocoesdelivery.dto.ErroResponse;
import com.delivery.promocoesdelivery.exception.NegocioException;

import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ErroResponse> negocio(NegocioException e) {
        return ResponseEntity.status(e.getStatus()).body(ErroResponse.de(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(ErroResponse.de(msg.isBlank() ? "Dados inválidos" : msg));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErroResponse> corpoInvalido(Exception e) {
        return ResponseEntity.badRequest().body(ErroResponse.de("Requisição malformada ou com valores inválidos"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> generico(Exception e) {
        if (e instanceof ErrorResponse er) { // 404, 405, 415... gerados pelo próprio Spring
            String detalhe = er.getBody().getDetail();
            return ResponseEntity.status(er.getStatusCode())
                    .body(ErroResponse.de(detalhe != null ? detalhe : e.getMessage()));
        }
        log.error("Erro inesperado", e);
        return ResponseEntity.internalServerError().body(ErroResponse.de("Erro interno do servidor"));
    }
}
