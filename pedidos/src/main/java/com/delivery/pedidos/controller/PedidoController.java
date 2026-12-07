package com.delivery.pedidos.controller;

import com.delivery.pedidos.dto.CheckoutRequestDTO;
import com.delivery.pedidos.dto.CheckoutResponseDTO;
import com.delivery.pedidos.dto.PedidoResponseDTO;
import com.delivery.pedidos.service.PedidoService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.UUID;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> buscarPorId(
            @PathVariable UUID id,
            Authentication authentication) {

        String clienteId = authentication.getName();

        return ResponseEntity.ok(pedidoService.buscarPorId(id, clienteId));
    }

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponseDTO> realizarCheckout(
            @RequestBody CheckoutRequestDTO dto,
            Authentication authentication,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    ) {
        String token = authorization.substring(7);
        String clienteId = authentication.getName();

        CheckoutResponseDTO resposta = pedidoService.realizarCheckout(
                dto,
                clienteId,
                token
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @PostMapping("/{id}/pagamento")
    public ResponseEntity<CheckoutResponseDTO> tentarPagamento(
            @PathVariable UUID id,
            @RequestBody CheckoutRequestDTO dto,
            Authentication authentication,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    ) {
        String token = authorization.substring(7);
        String clienteId = authentication.getName();

        CheckoutResponseDTO resposta = pedidoService.tentarPagamento(
                id, dto, clienteId, token
        );

        return ResponseEntity.ok(resposta);
    }
}
