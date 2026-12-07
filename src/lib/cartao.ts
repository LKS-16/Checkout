import type { Cartao } from '../types'

export const apenasDigitos = (texto: string) => texto.replace(/\D/g, '')

export function formatarNumero(texto: string): string {
  return apenasDigitos(texto).slice(0, 19).replace(/(\d{4})(?=\d)/g, '$1 ')
}

export function formatarValidade(texto: string): string {
  const digitos = apenasDigitos(texto).slice(0, 4)
  return digitos.length > 2 ? `${digitos.slice(0, 2)}/${digitos.slice(2)}` : digitos
}

export type ErrosCartao = Partial<Record<keyof Cartao, string>>

export function validarCartao(cartao: Cartao, agora = new Date()): ErrosCartao {
  const erros: ErrosCartao = {}

  const numero = apenasDigitos(cartao.numero)
  if (numero.length < 13 || numero.length > 19) erros.numero = 'Número de cartão inválido.'

  if (cartao.titular.trim().length < 3) erros.titular = 'Informe o nome impresso no cartão.'

  const [mes, ano] = cartao.validade.split('/').map(Number)
  if (!/^\d{2}\/\d{2}$/.test(cartao.validade) || mes < 1 || mes > 12) {
    erros.validade = 'Use o formato MM/AA.'
  } else if (new Date(2000 + ano, mes, 1) <= agora) {
    erros.validade = 'Cartão vencido.'
  }

  if (!/^\d{3,4}$/.test(cartao.cvv)) erros.cvv = 'CVV inválido.'

  return erros
}
