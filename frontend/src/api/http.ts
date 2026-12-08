import { limparToken, obterToken } from '../lib/auth'

export class ApiError extends Error {
  status: number

  constructor(status: number, mensagem: string) {
    super(mensagem)
    this.status = status
  }

  get naoAutenticado() {
    return this.status === 401
  }
}

const MENSAGENS: Record<number, string> = {
  401: 'Sua sessão expirou. Entre novamente.',
  500: 'Não foi possível concluir a operação. Confira os dados e tente novamente.',
  503: 'Serviço temporariamente indisponível. Tente novamente em instantes.',
}

// Padrão de erro da turma: { "erro": true, "mensagem": "..." }
async function lerMensagem(resposta: Response): Promise<string> {
  try {
    const corpo = await resposta.json()
    if (typeof corpo?.mensagem === 'string') return corpo.mensagem
  } catch {
    // corpo vazio ou não-JSON
  }
  return MENSAGENS[resposta.status] ?? 'Algo deu errado. Tente novamente.'
}

export async function requisicao<T>(
  caminho: string,
  opcoes: { metodo?: string; corpo?: unknown } = {},
): Promise<T> {
  const token = obterToken()
  const headers: Record<string, string> = {}
  if (token) headers.Authorization = `Bearer ${token}`
  if (opcoes.corpo !== undefined) headers['Content-Type'] = 'application/json'

  let resposta: Response
  try {
    resposta = await fetch(caminho, {
      method: opcoes.metodo ?? 'GET',
      headers,
      body: opcoes.corpo !== undefined ? JSON.stringify(opcoes.corpo) : undefined,
    })
  } catch {
    throw new ApiError(0, 'Não foi possível conectar ao servidor.')
  }

  if (!resposta.ok) {
    if (resposta.status === 401) limparToken()
    throw new ApiError(resposta.status, await lerMensagem(resposta))
  }

  return (await resposta.json()) as T
}
