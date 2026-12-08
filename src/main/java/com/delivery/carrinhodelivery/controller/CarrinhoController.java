package com.delivery.carrinhodelivery.controller;

import com.delivery.carrinhodelivery.dto.AdicionarItemDTO;
import com.delivery.carrinhodelivery.dto.AtualizarQuantidadeDTO;
import com.delivery.carrinhodelivery.entity.Carrinho;
import com.delivery.carrinhodelivery.security.UsuarioAutenticado;
import com.delivery.carrinhodelivery.service.CarrinhoService;
import com.delivery.carrinhodelivery.dto.AplicarCupomDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/carrinhos")
public class CarrinhoController {

    private final CarrinhoService carrinhoService;
    public CarrinhoController(CarrinhoService carrinhoService) {
        this.carrinhoService = carrinhoService;
    }

    @PostMapping
    public ResponseEntity<Carrinho> criarCarrinho(
            @RequestParam Long idRestaurante) {

        Carrinho carrinho = carrinhoService.criarCarrinho(
                UsuarioAutenticado.obterIdUsuario(),
                idRestaurante);

        return ResponseEntity.status(HttpStatus.CREATED).body(carrinho);
    }

    @GetMapping
    public ResponseEntity<Carrinho> buscarCarrinho(){

        Carrinho carrinho = carrinhoService.buscarCarrinho(
                UsuarioAutenticado.obterIdUsuario()
        );
        return ResponseEntity.ok(carrinho);

    }

    /** Apaga o carrinho (itens e cupom). Responde 204 mesmo se não houver carrinho. */
    @DeleteMapping
    public ResponseEntity<Void> excluirCarrinho(){

        carrinhoService.excluirCarrinho(UsuarioAutenticado.obterIdUsuario());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/itens")
    public ResponseEntity<Carrinho> adicionarItem(
            @Valid @RequestBody AdicionarItemDTO dto){

        Carrinho carrinho = carrinhoService.adicionarItem(
                UsuarioAutenticado.obterIdUsuario(),
                dto
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(carrinho);
    }

    @PutMapping("/itens/{idItem}")
    public ResponseEntity<Carrinho> atualizarQuantidade(
            @PathVariable Long idItem,
            @Valid @RequestBody AtualizarQuantidadeDTO dto){

        Carrinho carrinho = carrinhoService.atualizarQuantidade(
                UsuarioAutenticado.obterIdUsuario(),
                idItem,
                dto
        );

        return ResponseEntity.ok(carrinho);

    }

    @DeleteMapping("/itens/{idItem}")
    public ResponseEntity<Carrinho> removerItem(
            @PathVariable Long idItem){

        Carrinho carrinho = carrinhoService.removerItem(
                UsuarioAutenticado.obterIdUsuario(),
                idItem
        );
        return ResponseEntity.ok(carrinho);
    }

    @DeleteMapping("/itens")
    public ResponseEntity<Carrinho> esvaziarCarrinho(){

        Carrinho carrinho = carrinhoService.esvaziarCarrinho(
                UsuarioAutenticado.obterIdUsuario()
        );
        return ResponseEntity.ok(carrinho);
    }

    //PROMOÇÕES
    @PutMapping("/cupom")
    public ResponseEntity<Carrinho> aplicarCupom(
            @Valid @RequestBody AplicarCupomDTO dto){

        return ResponseEntity.ok(carrinhoService.aplicarCupom(
                UsuarioAutenticado.obterIdUsuario(), dto.codigo()));
    }

    @DeleteMapping("/cupom")
    public ResponseEntity<Carrinho> removerCupom(){

        return ResponseEntity.ok(carrinhoService.removerCupom(
                UsuarioAutenticado.obterIdUsuario()));
    }
}
