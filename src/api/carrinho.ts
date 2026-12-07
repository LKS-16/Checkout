import type { Carrinho } from '../types'
import { ApiError, requisicao } from './http'

const BASE = '/api/carrinho'

// 404 = usuário ainda não tem carrinho (não é um erro para a tela)
export async function buscarCarrinho(): Promise<Carrinho | null> {
  try {
    return await requisicao<Carrinho>(BASE)
  } catch (erro) {
    if (erro instanceof ApiError && erro.status === 404) return null
    throw erro
  }
}

export const criarCarrinho = (idRestaurante: number) =>
  requisicao<Carrinho>(`${BASE}?idRestaurante=${idRestaurante}`, { metodo: 'POST' })

export const adicionarItem = (idProduto: number, quantidade = 1) =>
  requisicao<Carrinho>(`${BASE}/itens`, {
    metodo: 'POST',
    corpo: { idProduto, quantidade },
  })

export const atualizarQuantidade = (idItem: number, quantidade: number) =>
  requisicao<Carrinho>(`${BASE}/itens/${idItem}`, {
    metodo: 'PUT',
    corpo: { quantidade },
  })

export const removerItem = (idItem: number) =>
  requisicao<Carrinho>(`${BASE}/itens/${idItem}`, { metodo: 'DELETE' })

export const esvaziarCarrinho = () =>
  requisicao<Carrinho>(`${BASE}/itens`, { metodo: 'DELETE' })
