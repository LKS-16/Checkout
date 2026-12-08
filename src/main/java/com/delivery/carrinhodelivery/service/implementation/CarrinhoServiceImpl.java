package com.delivery.carrinhodelivery.service.implementation;

import com.delivery.carrinhodelivery.client.PromocoesClient;
import com.delivery.carrinhodelivery.dto.*;
import com.delivery.carrinhodelivery.client.CatalogoClient;
import com.delivery.carrinhodelivery.entity.Carrinho;
import com.delivery.carrinhodelivery.entity.ItemCarrinho;
import com.delivery.carrinhodelivery.exception.*;
import com.delivery.carrinhodelivery.repository.CarrinhoRepository;
import com.delivery.carrinhodelivery.service.CarrinhoService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CarrinhoServiceImpl implements CarrinhoService {

        private static final Logger log = LoggerFactory.getLogger(CarrinhoServiceImpl.class);

    private final CarrinhoRepository carrinhoRepository;
    private final CatalogoClient catalogoClient;
    private final PromocoesClient promocoesClient;

    public CarrinhoServiceImpl(
            CarrinhoRepository carrinhoRepository,
            CatalogoClient catalogoClient,
            PromocoesClient promocoesClient) {

        this.carrinhoRepository = carrinhoRepository;
        this.catalogoClient = catalogoClient;
        this.promocoesClient = promocoesClient;
    }

    @Override
    public Carrinho buscarCarrinho(UUID idUsuario) {

        if (idUsuario == null) {
            throw new IllegalArgumentException(
                    "O ID do usuário é obrigatório!"
            );
        }

        return carrinhoRepository.findByIdUsuario(idUsuario)
                .orElseThrow(() -> new CarrinhoNaoEncontradoException(
                        "Carrinho não encontrado!"
                ));
    }

    @Override
    public Carrinho criarCarrinho(UUID idUsuario, Long idRestaurante) {

        if (idUsuario == null) {
            throw new IllegalArgumentException(
                    "O ID do usuário é obrigatório!"
            );
        }

        if (carrinhoRepository.existsByIdUsuario(idUsuario)) {
            throw new CarrinhoJaExisteException(
                    "Usuário já possui um carrinho!"
            );
        }

        if (idRestaurante == null || idRestaurante <= 0) {
            throw new IllegalArgumentException(
                    "O ID do restaurante é obrigatório e deve ser positivo!"
            );
        }

        Carrinho carrinho = new Carrinho();

        carrinho.setIdUsuario(idUsuario);
        carrinho.setIdRestaurante(idRestaurante);

        LocalDateTime agora = LocalDateTime.now();
        carrinho.setDataCriacao(agora);
        carrinho.setDataAtualizacao(agora);

        return carrinhoRepository.save(carrinho);
    }

    @Override
    public Carrinho adicionarItem(UUID idUsuario, AdicionarItemDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Os dados do item são obrigatórios!"
            );
        }

        if (dto.idProduto() == null || dto.idProduto() <= 0) {
            throw new IllegalArgumentException(
                    "O ID do produto deve ser positivo!"
            );
        }

        if (dto.quantidade() == null || dto.quantidade() <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero!"
            );
        }

        Carrinho carrinho = buscarCarrinho(idUsuario);

        List<ProdutoCatalogoDTO> produtos = catalogoClient.validarProdutos(
                new ValidarProdutoCatalogoRequest(
                        carrinho.getIdRestaurante(),
                        List.of(
                                new ItemValidacaoCatalogoDTO(
                                        dto.idProduto(),
                                        dto.quantidade()
                                )
                        )
                )
        );

        if (produtos.isEmpty()) {
            throw new ProdutoNaoEncontradoException(
                    "Produto não encontrado no Catálogo!"
            );
        }

        ProdutoCatalogoDTO produto = produtos.get(0);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException(
                    "Produto não encontrado no Catálogo!"
            );
        }

        if (!Boolean.TRUE.equals(produto.disponivel())) {
            throw new IllegalArgumentException(
                    "O produto não está disponível!"
            );
        }

        if (produto.restauranteId() == null ||
                !produto.restauranteId().equals(carrinho.getIdRestaurante())) {

            throw new IllegalArgumentException(
                    "O produto pertence a outro restaurante!"
            );
        }

        if (produto.idProduto() == null ||
                !produto.idProduto().equals(dto.idProduto())) {

            throw new CatalogoIndisponivelException(
                    "Resposta do Catalogo inválida!"
            );
        }

        if (produto.nome() == null || produto.nome().isBlank()) {
            throw new CatalogoIndisponivelException(
                    "O Catálogo retornou um nome de produto inválido!"
            );
        }

        if (produto.precoCentavos() == null ||
                produto.precoCentavos() <= 0) {

            throw new CatalogoIndisponivelException(
                    "O Catálogo retornou um preço inválido!"
            );
        }

        ItemCarrinho itemExistente = carrinho.getItens().stream()
                .filter(item -> item.getIdProduto().equals(dto.idProduto()))
                .findFirst()
                .orElse(null);

        if (itemExistente != null) {
            itemExistente.setPrecoUnitarioCentavos(produto.precoCentavos());
            itemExistente.setNomeProduto(produto.nome());
            itemExistente.setQuantidade(
                    Math.addExact(itemExistente.getQuantidade(), dto.quantidade())
            );
        } else {

            ItemCarrinho novoItem = new ItemCarrinho();

            novoItem.setIdProduto(produto.idProduto());
            novoItem.setNomeProduto(produto.nome());
            novoItem.setPrecoUnitarioCentavos(produto.precoCentavos());
            novoItem.setQuantidade(dto.quantidade());

            novoItem.setCarrinho(carrinho);

            carrinho.getItens().add(novoItem);
        }
        recalcularCupom(carrinho);
        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.save(carrinho);
    }

    @Override
    public Carrinho atualizarQuantidade(
            UUID idUsuario,
            Long idItem,
            AtualizarQuantidadeDTO dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Os dados da quantidade são obrigatórios!"
            );
        }

        if (dto.quantidade() == null || dto.quantidade() <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero!"
            );
        }

        if (idItem == null || idItem <= 0) {
            throw new IllegalArgumentException(
                    "O ID do item deve ser positivo!"
            );
        }

        Carrinho carrinho = buscarCarrinho(idUsuario);

        ItemCarrinho item = carrinho.getItens().stream()
                .filter(i -> i.getIdItem().equals(idItem))
                .findFirst()
                .orElseThrow(() -> new ItemNaoEncontradoException(
                        "Item não encontrado no carrinho!"
                ));


        item.setQuantidade(dto.quantidade());
        recalcularCupom(carrinho);
        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.save(carrinho);
    }

    @Override
    public Carrinho removerItem(UUID idUsuario, Long idItem) {

        if (idItem == null || idItem <= 0) {
            throw new IllegalArgumentException(
                    "O ID do item deve ser positivo!"
            );
        }

        Carrinho carrinho = buscarCarrinho(idUsuario);

        ItemCarrinho item = carrinho.getItens().stream()
                .filter(i -> i.getIdItem().equals(idItem))
                .findFirst()
                .orElseThrow(() -> new ItemNaoEncontradoException(
                        "Item não  encontrado no carrinho!"
                ));

        carrinho.getItens().remove(item);
        
        recalcularCupom(carrinho);
        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.save(carrinho);
    }

    @Override
    public Carrinho esvaziarCarrinho(UUID idUsuario) {

        Carrinho carrinho = buscarCarrinho(idUsuario);

        carrinho.getItens().clear();
        recalcularCupom(carrinho);
        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.save(carrinho);
    }

    /**
     * Apaga o carrinho do usuário, para ele poder começar outro em qualquer restaurante.
     * Idempotente: sem carrinho, não faz nada. O Pedidos chama depois do pagamento aprovado.
     */
    @Override
    public void excluirCarrinho(UUID idUsuario) {

        if (idUsuario == null) {
            throw new IllegalArgumentException(
                    "O ID do usuário é obrigatório!"
            );
        }

        carrinhoRepository.findByIdUsuario(idUsuario)
                .ifPresent(carrinhoRepository::delete);
    }

    //PROMOÇÕES
    @Override
    public Carrinho aplicarCupom(UUID idUsuario, String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código do cupom é obrigatório!");
        }

        Carrinho carrinho = buscarCarrinho(idUsuario);

        if (carrinho.getItens().isEmpty()) {
            throw new IllegalArgumentException(
                    "Adicione itens ao carrinho antes de aplicar um cupom!");
        }

        Long subtotal = carrinho.calcularSubtotal();

        ValidacaoCupomDTO validacao = promocoesClient.validarCupom(
                codigo.trim(), subtotal);

        if (validacao == null) {
            throw new PromocoesIndisponivelException(
                    "Resposta inválida do serviço de Promoções!");
        }

        if (!validacao.valido()) {
            throw new IllegalArgumentException(
                    validacao.mensagem() != null
                            ? validacao.mensagem()
                            : "Cupom inválido!");
        }

        if (validacao.descontoCentavos() <= 0 ||
                validacao.descontoCentavos() > subtotal) {
            throw new PromocoesIndisponivelException(
                    "O serviço de Promoções retornou um desconto inválido!");
        }

        carrinho.setCodigoCupom(codigo.trim().toUpperCase());
        carrinho.setDescontoCentavos(validacao.descontoCentavos());
        carrinho.setDataAtualizacao(LocalDateTime.now());

        return carrinhoRepository.save(carrinho);
    }

    @Override
    public Carrinho removerCupom(UUID idUsuario) {
        Carrinho carrinho = buscarCarrinho(idUsuario);
        limparCupom(carrinho);
        carrinho.setDataAtualizacao(LocalDateTime.now());
        return carrinhoRepository.save(carrinho);
    }

    private void recalcularCupom(Carrinho carrinho) {

        if (carrinho.getCodigoCupom() == null) {
            return;
        }

        if (carrinho.getItens().isEmpty()) {
            limparCupom(carrinho);
            return;
        }

        try {
            Long subtotal = carrinho.calcularSubtotal();

            ValidacaoCupomDTO validacao = promocoesClient.validarCupom(
                    carrinho.getCodigoCupom(), subtotal);

            if (validacao == null || !validacao.valido()) {
                limparCupom(carrinho);
                return;
            }

            long desconto = validacao.descontoCentavos();

            if (desconto <= 0 || desconto > subtotal) {
                limparCupom(carrinho);
                return;
            }

            carrinho.setDescontoCentavos(desconto);

        } catch (PromocoesIndisponivelException ex) {
            log.warn(
                    "Promoções indisponível. Cupom removido para evitar desconto desatualizado: {}",
                    carrinho.getCodigoCupom()
            );

            limparCupom(carrinho);
        }
    }

    private void limparCupom(Carrinho carrinho) {
        carrinho.setCodigoCupom(null);
        carrinho.setDescontoCentavos(0L);
    }
}
