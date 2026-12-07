// Contratos do backend (Equipe 3). Valores em centavos.

export interface ItemCarrinho {
  idItem: number
  idProduto: number
  nomeProduto: string
  precoUnitarioCentavos: number
  quantidade: number
}

export interface Carrinho {
  idCarrinho: string
  idRestaurante: number
  codigoCupom: string | null
  descontoCentavos: number
  itens: ItemCarrinho[]
  subtotal: number
  total: number
}

export type MetodoPagamento = 'pix' | 'cartao_credito'

export interface Cartao {
  numero: string
  titular: string
  validade: string
  cvv: string
}

export interface CheckoutRequest {
  metodo: MetodoPagamento
  cartao?: Cartao
}

export interface CheckoutResponse {
  pedidoId: string
  status: string
  valorTotalCentavos: number
}

export interface Pedido {
  id: string
  restaurante_id: string
  valor_total_centavos: number
  status: string
}
