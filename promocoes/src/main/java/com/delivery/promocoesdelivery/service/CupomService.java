package com.delivery.promocoesdelivery.service;

import com.delivery.promocoesdelivery.entity.Cupom;
import com.delivery.promocoesdelivery.entity.TipoDesconto;
import com.delivery.promocoesdelivery.repository.CupomRepository;
import com.delivery.promocoesdelivery.exception.NegocioException;

import com.delivery.promocoesdelivery.dto.Dtos.CupomRequest;
import com.delivery.promocoesdelivery.dto.Dtos.ValidacaoResponse;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CupomService {
    private final CupomRepository repo;

    public Cupom criar(CupomRequest r) {
        String codigo = norm(r.codigo());
        if (repo.existsByCodigo(codigo)) {
            throw new NegocioException(HttpStatus.CONFLICT, "Já existe um cupom com o código " + codigo);
        }
        Cupom c = new Cupom();
        c.setCodigo(codigo);
        return repo.save(aplicar(c, r));
    }

    public List<Cupom> listar() {
        return repo.findAll();
    }

    public Cupom buscar(String codigo) {
        return repo.findByCodigo(norm(codigo))
                .orElseThrow(() -> NegocioException.naoEncontrado("Cupom não encontrado: " + codigo));
    }

    public Cupom atualizar(String codigo, CupomRequest r) {
        return repo.save(aplicar(buscar(codigo), r));
    }

    public void remover(String codigo) {
        repo.delete(buscar(codigo));
    }

    /** Só consulta: diz se o cupom vale e quanto desconta (não gasta um uso). */
    public ValidacaoResponse validar(String codigo, long subtotal) {
        Optional<Cupom> c = repo.findByCodigo(norm(codigo));
        return c.map(cupom -> avaliar(cupom, subtotal))
                .orElseGet(() -> new ValidacaoResponse(false, 0, "Cupom não encontrado"));
    }

    /** Chamado pelo serviço de Pedidos ao fechar o pedido: valida e gasta um uso. */
    @Transactional
    public ValidacaoResponse consumir(String codigo, long subtotal) {
        Optional<Cupom> oc = repo.findByCodigo(norm(codigo));
        if (oc.isEmpty()) {
            return new ValidacaoResponse(false, 0, "Cupom não encontrado");
        }
        ValidacaoResponse v = avaliar(oc.get(), subtotal);
        if (!v.valido()) {
            return v;
        }
        if (repo.consumirUso(oc.get().getId()) == 0) {
            return new ValidacaoResponse(false, 0, "Cupom esgotado");
        }
        return v;
    }

    private ValidacaoResponse avaliar(Cupom c, long subtotal) {
        String motivo = c.motivoInvalido(subtotal);
        return motivo != null
                ? new ValidacaoResponse(false, 0, motivo)
                : new ValidacaoResponse(true, c.calcularDesconto(subtotal), "Cupom aplicado");
    }

    private Cupom aplicar(Cupom c, CupomRequest r) {
        if (r.tipo() == TipoDesconto.PERCENTUAL && r.valor() > 100) {
            throw NegocioException.requisicaoInvalida("Desconto percentual deve estar entre 1 e 100");
        }
        c.setTipo(r.tipo());
        c.setValor(r.valor());
        c.setValorMinimoCentavos(r.valorMinimoCentavos());
        c.setValidade(r.validade());
        c.setUsosMaximos(r.usosMaximos());
        if (r.ativo() != null) {
            c.setAtivo(r.ativo());
        }
        return c;
    }

    private String norm(String codigo) {
        return codigo.trim().toUpperCase();
    }
}
