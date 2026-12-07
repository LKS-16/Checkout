import { useState, type FormEvent, type ReactNode } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { realizarCheckout, tentarPagamento } from '../api/pedidos'
import { ApiError } from '../api/http'
import Cabecalho from '../components/Cabecalho'
import EntrarComToken from '../components/EntrarComToken'
import ResumoValores from '../components/ResumoValores'
import { useCarrinho } from '../context/CarrinhoContext'
import {
  apenasDigitos,
  formatarNumero,
  formatarValidade,
  validarCartao,
  type ErrosCartao,
} from '../lib/cartao'
import { formatarCentavos } from '../lib/formato'
import type { Cartao, CheckoutRequest, MetodoPagamento } from '../types'

// Quando vem da tela do pedido pendente, paga o pedido existente em vez de criar outro
interface EstadoRetentativa {
  pedidoId?: string
  valorTotalCentavos?: number
}

const CARTAO_VAZIO: Cartao = { numero: '', titular: '', validade: '', cvv: '' }

export default function Checkout() {
  const { carrinho, autenticado, carregando, esvaziar } = useCarrinho()
  const navigate = useNavigate()
  const retentativa = (useLocation().state as EstadoRetentativa | null) ?? {}

  const [metodo, setMetodo] = useState<MetodoPagamento>('pix')
  const [cartao, setCartao] = useState<Cartao>(CARTAO_VAZIO)
  const [errosCartao, setErrosCartao] = useState<ErrosCartao>({})
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  const itens = carrinho?.itens ?? []

  if (!autenticado) {
    return (
      <>
        <Cabecalho />
        <main className="pagina">
          <h1>Finalizar compra</h1>
          <EntrarComToken />
        </main>
      </>
    )
  }

  if (carregando) return null

  if (!retentativa.pedidoId && itens.length === 0) {
    return <Navigate to="/carrinho" replace />
  }

  const total = retentativa.pedidoId
    ? (retentativa.valorTotalCentavos ?? 0)
    : (carrinho?.total ?? 0)

  function atualizarCartao(campo: keyof Cartao, valor: string) {
    setCartao(atual => ({ ...atual, [campo]: valor }))
  }

  async function finalizar(evento: FormEvent) {
    evento.preventDefault()
    setErro(null)

    let dados: CheckoutRequest = { metodo: 'pix' }

    if (metodo === 'cartao_credito') {
      const erros = validarCartao(cartao)
      setErrosCartao(erros)
      if (Object.keys(erros).length > 0) return

      dados = {
        metodo,
        cartao: {
          numero: apenasDigitos(cartao.numero),
          titular: cartao.titular.trim(),
          validade: cartao.validade,
          cvv: cartao.cvv,
        },
      }
    }

    setEnviando(true)
    try {
      const resposta = retentativa.pedidoId
        ? await tentarPagamento(retentativa.pedidoId, dados)
        : await realizarCheckout(dados)

      // Navega antes de esvaziar para a guarda "carrinho vazio" não redirecionar
      navigate(`/pedido/${resposta.pedidoId}`, { replace: true })
      if (!retentativa.pedidoId) void esvaziar()
    } catch (e) {
      setErro(e instanceof ApiError ? e.message : 'Algo deu errado. Tente novamente.')
      setEnviando(false)
    }
  }

  return (
    <>
      <Cabecalho />

      <main className="pagina">
        <h1>Finalizar compra</h1>

        <div className="carrinho-layout">
          <form className="painel form-checkout" onSubmit={finalizar} noValidate>
            <fieldset disabled={enviando}>
              <legend>Forma de pagamento</legend>

              <label className="opcao-pagamento">
                <input
                  type="radio"
                  name="metodo"
                  checked={metodo === 'pix'}
                  onChange={() => setMetodo('pix')}
                />
                Pix
              </label>
              <label className="opcao-pagamento">
                <input
                  type="radio"
                  name="metodo"
                  checked={metodo === 'cartao_credito'}
                  onChange={() => setMetodo('cartao_credito')}
                />
                Cartão de crédito
              </label>

              {metodo === 'cartao_credito' && (
                <div className="campos-cartao">
                  <Campo rotulo="Número do cartão" erro={errosCartao.numero}>
                    <input
                      inputMode="numeric"
                      autoComplete="cc-number"
                      placeholder="0000 0000 0000 0000"
                      value={cartao.numero}
                      onChange={e => atualizarCartao('numero', formatarNumero(e.target.value))}
                    />
                  </Campo>
                  <Campo rotulo="Nome impresso no cartão" erro={errosCartao.titular}>
                    <input
                      autoComplete="cc-name"
                      value={cartao.titular}
                      onChange={e => atualizarCartao('titular', e.target.value)}
                    />
                  </Campo>
                  <div className="campos-linha">
                    <Campo rotulo="Validade" erro={errosCartao.validade}>
                      <input
                        inputMode="numeric"
                        autoComplete="cc-exp"
                        placeholder="MM/AA"
                        value={cartao.validade}
                        onChange={e => atualizarCartao('validade', formatarValidade(e.target.value))}
                      />
                    </Campo>
                    <Campo rotulo="CVV" erro={errosCartao.cvv}>
                      <input
                        inputMode="numeric"
                        autoComplete="cc-csc"
                        maxLength={4}
                        value={cartao.cvv}
                        onChange={e => atualizarCartao('cvv', apenasDigitos(e.target.value))}
                      />
                    </Campo>
                  </div>
                </div>
              )}

              {metodo === 'pix' && (
                <p className="dica">Nenhum dado adicional é necessário para pagar com Pix.</p>
              )}
            </fieldset>

            {erro && (
              <p className="mensagem-erro" role="alert">
                {erro}
              </p>
            )}

            <button className="botao-primario" type="submit" disabled={enviando}>
              {enviando ? 'Processando…' : `Pagar ${formatarCentavos(total)}`}
            </button>
            <Link className="botao-link" to="/carrinho">
              Voltar ao carrinho
            </Link>
          </form>

          <aside className="painel resumo" aria-label="Resumo do pedido">
            <h2>Resumo do pedido</h2>
            {carrinho && !retentativa.pedidoId ? (
              <>
                <ul className="resumo-itens">
                  {itens.map(item => (
                    <li key={item.idItem}>
                      <span>
                        {item.quantidade}× {item.nomeProduto}
                      </span>
                      <span>{formatarCentavos(item.precoUnitarioCentavos * item.quantidade)}</span>
                    </li>
                  ))}
                </ul>
                <ResumoValores carrinho={carrinho} />
              </>
            ) : (
              <p>
                Pedido nº {retentativa.pedidoId?.slice(0, 8)} — total{' '}
                <strong>{formatarCentavos(total)}</strong>
              </p>
            )}
          </aside>
        </div>
      </main>
    </>
  )
}

function Campo({
  rotulo,
  erro,
  children,
}: {
  rotulo: string
  erro?: string
  children: ReactNode
}) {
  return (
    <label className="campo">
      <span>{rotulo}</span>
      {children}
      {erro && <small className="erro-campo">{erro}</small>}
    </label>
  )
}
