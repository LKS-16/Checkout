import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import * as api from '../api/carrinho'
import { ApiError } from '../api/http'
import { limparToken, obterToken, salvarToken } from '../lib/auth'
import type { Carrinho } from '../types'

// O backend exige um restaurante ao criar o carrinho.
const ID_RESTAURANTE = Number(import.meta.env.VITE_ID_RESTAURANTE) || 1

interface CarrinhoContextoValor {
  carrinho: Carrinho | null
  autenticado: boolean
  carregando: boolean // primeira carga
  ocupado: boolean // alguma operação em andamento
  quantidadeTotal: number
  entrar: (token: string) => void
  sair: () => void
  // As ações devolvem a mensagem de erro (ou null quando deu certo)
  adicionarProduto: (idProduto: number) => Promise<string | null>
  alterarQuantidade: (idItem: number, quantidade: number) => Promise<string | null>
  remover: (idItem: number) => Promise<string | null>
  esvaziar: () => Promise<string | null>
  recarregar: () => Promise<void>
}

const CarrinhoContexto = createContext<CarrinhoContextoValor | null>(null)

export function CarrinhoProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState(obterToken)
  const [carrinho, setCarrinho] = useState<Carrinho | null>(null)
  const [carregando, setCarregando] = useState(() => obterToken() !== null)
  const [ocupado, setOcupado] = useState(false)

  const tratarErro = useCallback((erro: unknown): string => {
    if (erro instanceof ApiError) {
      if (erro.naoAutenticado) setToken(null)
      return erro.message
    }
    return 'Algo deu errado. Tente novamente.'
  }, [])

  const recarregar = useCallback(async () => {
    try {
      setCarrinho(await api.buscarCarrinho())
    } catch (erro) {
      tratarErro(erro)
    }
  }, [tratarErro])

  useEffect(() => {
    if (!token) return
    let ativo = true
    api
      .buscarCarrinho()
      .then(dados => ativo && setCarrinho(dados))
      .catch(tratarErro)
      .finally(() => ativo && setCarregando(false))
    return () => {
      ativo = false
    }
  }, [token, tratarErro])

  // Avisa outras partes da página/aplicação que o carrinho mudou
  useEffect(() => {
    window.dispatchEvent(
      new CustomEvent('checkout:cart-updated', { detail: { carrinho } }),
    )
  }, [carrinho])

  const executar = useCallback(
    async (operacao: () => Promise<Carrinho>): Promise<string | null> => {
      if (!obterToken()) return 'Entre na sua conta para usar o carrinho.'
      setOcupado(true)
      try {
        setCarrinho(await operacao())
        return null
      } catch (erro) {
        return tratarErro(erro)
      } finally {
        setOcupado(false)
      }
    },
    [tratarErro],
  )

  const adicionarProduto = useCallback(
    (idProduto: number) =>
      executar(async () => {
        if (!carrinho) {
          try {
            await api.criarCarrinho(ID_RESTAURANTE)
          } catch (erro) {
            // 409: o carrinho já existia (estado local desatualizado)
            if (!(erro instanceof ApiError && erro.status === 409)) throw erro
          }
        }
        return api.adicionarItem(idProduto)
      }),
    [carrinho, executar],
  )

  const valor = useMemo<CarrinhoContextoValor>(
    () => ({
      carrinho: token ? carrinho : null,
      autenticado: token !== null,
      carregando: token !== null && carregando,
      ocupado,
      quantidadeTotal:
        (token ? carrinho : null)?.itens.reduce((total, item) => total + item.quantidade, 0) ?? 0,
      entrar: novo => {
        salvarToken(novo)
        setCarregando(true)
        setToken(novo.trim())
      },
      sair: () => {
        limparToken()
        setToken(null)
      },
      adicionarProduto,
      alterarQuantidade: (idItem, quantidade) =>
        executar(() => api.atualizarQuantidade(idItem, quantidade)),
      remover: idItem => executar(() => api.removerItem(idItem)),
      esvaziar: () => executar(api.esvaziarCarrinho),
      recarregar,
    }),
    [carrinho, token, carregando, ocupado, adicionarProduto, executar, recarregar],
  )

  return <CarrinhoContexto value={valor}>{children}</CarrinhoContexto>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useCarrinho() {
  const contexto = useContext(CarrinhoContexto)
  if (!contexto) throw new Error('useCarrinho deve ser usado dentro de CarrinhoProvider')
  return contexto
}
