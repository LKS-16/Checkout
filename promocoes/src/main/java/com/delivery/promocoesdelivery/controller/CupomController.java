package com.delivery.promocoesdelivery.controller;

import com.delivery.promocoesdelivery.service.CupomService;

import com.delivery.promocoesdelivery.dto.Dtos.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cupons")
@RequiredArgsConstructor
@Tag(name = "Promoções", description = "CRUD de cupons, validação (simulação) e consumo (usado por Pedidos)")
public class CupomController {
    private final CupomService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CupomResponse criar(@Valid @RequestBody CupomRequest r) {
        return CupomResponse.de(service.criar(r));
    }

    @GetMapping
    public List<CupomResponse> listar() {
        return service.listar().stream().map(CupomResponse::de).toList();
    }

    @GetMapping("/{codigo}")
    public CupomResponse buscar(@PathVariable String codigo) {
        return CupomResponse.de(service.buscar(codigo));
    }

    @PutMapping("/{codigo}")
    public CupomResponse atualizar(@PathVariable String codigo, @Valid @RequestBody CupomRequest r) {
        return CupomResponse.de(service.atualizar(codigo, r));
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String codigo) {
        service.remover(codigo);
    }

    @PostMapping("/validar")
    public ValidacaoResponse validar(@Valid @RequestBody ValidarRequest r) {
        return service.validar(r.codigo(), r.subtotalCentavos());
    }

    @PostMapping("/{codigo}/consumir")
    public ValidacaoResponse consumir(@PathVariable String codigo, @Valid @RequestBody ConsumirRequest r) {
        return service.consumir(codigo, r.subtotalCentavos());
    }
}
