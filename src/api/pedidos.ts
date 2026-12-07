import type { CheckoutRequest, CheckoutResponse, Pedido } from '../types'
import { requisicao } from './http'

const BASE = '/api/pedidos'

export const realizarCheckout = (dados: CheckoutRequest) =>
  requisicao<CheckoutResponse>(`${BASE}/checkout`, { metodo: 'POST', corpo: dados })

// Nova tentativa de pagamento de um pedido que ficou em "pendente_pagamento"
export const tentarPagamento = (pedidoId: string, dados: CheckoutRequest) =>
  requisicao<CheckoutResponse>(`${BASE}/${pedidoId}/pagamento`, {
    metodo: 'POST',
    corpo: dados,
  })

export const buscarPedido = (pedidoId: string) =>
  requisicao<Pedido>(`${BASE}/${pedidoId}`)
