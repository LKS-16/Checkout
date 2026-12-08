import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ApiError } from '../api/http'
import { buscarPedido } from '../api/pedidos'
import Cabecalho from '../components/Cabecalho'
import EntrarComToken from '../components/EntrarComToken'
import { useCarrinho } from '../context/CarrinhoContext'
import { formatarCentavos } from '../lib/formato'
import type { Pedido } from '../types'

const TITULOS: Record<string, string> = {
  pago: 'Pedido confirmado!',
  pendente_pagamento: 'Pedido recebido — pagamento pendente',
  pagamento_recusado: 'Pagamento recusado',
}

export default function PedidoConfirmado() {
  const { id } = useParams()
  const { autenticado } = useCarrinho()
  const [pedido, setPedido] = useState<Pedido | null>(null)
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    if (!id || !autenticado) return
    let ativo = true
    buscarPedido(id)
      .then(dados => ativo && setPedido(dados))
      .catch(e => ativo && setErro(e instanceof ApiError ? e.message : 'Não foi possível carregar o pedido.'))
    return () => {
      ativo = false
    }
  }, [id, autenticado])

  return (
    <>
      <Cabecalho />

      <main className="pagina">
        {!autenticado ? (
          <EntrarComToken />
        ) : erro ? (
          <p className="mensagem-erro" role="alert">
            {erro}
          </p>
        ) : !pedido ? (
          <p className="painel painel-centro">Carregando pedido…</p>
        ) : (
          <section className="painel painel-centro">
            <h1>{TITULOS[pedido.status] ?? `Pedido ${pedido.status}`}</h1>
            <p>
              Pedido nº <strong>{pedido.id.slice(0, 8)}</strong> · Total{' '}
              <strong>{formatarCentavos(pedido.valor_total_centavos)}</strong>
            </p>

            {pedido.status === 'pendente_pagamento' && (
              <>
                <p>Não conseguimos confirmar o pagamento agora. Você pode tentar novamente.</p>
                <Link
                  className="botao-primario"
                  to="/checkout"
                  state={{ pedidoId: pedido.id, valorTotalCentavos: pedido.valor_total_centavos }}
                >
                  Tentar pagar novamente
                </Link>
              </>
            )}

            <Link className="botao-link" to="/">
              Voltar ao início
            </Link>
          </section>
        )}
      </main>
    </>
  )
}
