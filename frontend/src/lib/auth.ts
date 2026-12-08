// O login é responsabilidade do serviço de Identidade. Aqui só guardamos o JWT
// que ele emitiu, para enviar em todas as chamadas ao Carrinho e aos Pedidos.
const CHAVE = 'checkout-token'

export function obterToken(): string | null {
  try {
    return localStorage.getItem(CHAVE)
  } catch {
    return null
  }
}

export function salvarToken(token: string) {
  localStorage.setItem(CHAVE, token.trim())
}

export function limparToken() {
  localStorage.removeItem(CHAVE)
}
