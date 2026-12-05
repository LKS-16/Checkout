package com.delivery.carrinhodelivery.exception.handler;

import com.delivery.carrinhodelivery.dto.ErroResponseDTO;
import com.delivery.carrinhodelivery.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CarrinhoNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarCarrinhoNaoEncontrado(
            CarrinhoNaoEncontradoException ex){

        ErroResponseDTO erro = new ErroResponseDTO(true, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(CarrinhoJaExisteException.class)
    public ResponseEntity<ErroResponseDTO> tratarCarrinhoJaExiste(
            CarrinhoJaExisteException ex){

        ErroResponseDTO erro = new ErroResponseDTO(true, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    @ExceptionHandler(ItemNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarItemNaoEncontrado(
            ItemNaoEncontradoException ex){

        ErroResponseDTO erro = new ErroResponseDTO(true, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarProdutoNaoEncontrado(
            ProdutoNaoEncontradoException ex){

        ErroResponseDTO erro = new ErroResponseDTO(true, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }
    @ExceptionHandler(PromocoesIndisponivelException.class)
    public ResponseEntity<ErroResponseDTO> tratarPromocoesIndisponivel(
            PromocoesIndisponivelException ex){

        ErroResponseDTO erro = new ErroResponseDTO(true, ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(erro);
    }
    @ExceptionHandler(CatalogoIndisponivelException.class)
    public ResponseEntity<ErroResponseDTO> tratarCatalogoIndisponivel(
            CatalogoIndisponivelException ex){

        ErroResponseDTO erro = new ErroResponseDTO(true, ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(erro);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponseDTO> tratarArgumentoInvalido(
            IllegalArgumentException ex){

        ErroResponseDTO erro = new ErroResponseDTO(true, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> tratarErroDeValidacao(
            MethodArgumentNotValidException ex) {

        String mensagem = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Dados informados inválidos!");

        ErroResponseDTO erro = new ErroResponseDTO(true, mensagem);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponseDTO> tratarMetodoNaoPermitido(
            HttpRequestMethodNotSupportedException ex) {

        ErroResponseDTO erro = new ErroResponseDTO(
                true,
                "Método HTTP não permitido para este recurso!"
        );

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(erro);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDTO> tratarErroInterno(Exception ex) {

        log.error("Erro interno inesperado na aplicação!", ex);

        ErroResponseDTO erro = new ErroResponseDTO(
                true,
                "Ocorreu um erro interno no servidor!"
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(erro);
    }


    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ErroResponseDTO> tratarTokenInvalido(
            TokenInvalidoException ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ErroResponseDTO(true, ex.getMessage()));
    }

    @ExceptionHandler(AutenticacaoIndisponivelException.class)
    public ResponseEntity<ErroResponseDTO> tratarAutenticacaoIndisponivel(
            AutenticacaoIndisponivelException ex) {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErroResponseDTO(true, ex.getMessage()));
    }


}
