import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import Cabecalho from '../components/Cabecalho'
import EntrarComToken from '../components/EntrarComToken'
import ResumoValores from '../components/ResumoValores'
import { useCarrinho } from '../context/CarrinhoContext'
import { formatarCentavos } from '../lib/formato'
import { produtos } from '../produtos.ts'

const QUANTIDADE_MAXIMA = 99

export default function Carrinho() {
  const { carrinho, autenticado, carregando, ocupado, alterarQuantidade, remover, esvaziar } =
    useCarrinho()
  const navigate = useNavigate()
  const [erro, setErro] = useState<string | null>(null)
  const [confirmandoEsvaziar, setConfirmandoEsvaziar] = useState(false)

  const itens = carrinho?.itens ?? []

  async function agir(operacao: Promise<string | null>) {
    setErro(await operacao)
  }

  async function confirmarEsvaziar() {
    setConfirmandoEsvaziar(false)
    await agir(esvaziar())
  }

  return (
    <>
      <Cabecalho />

      <main className="pagina">
        <h1>Seu carrinho</h1>

        {!autenticado ? (
          <EntrarComToken />
        ) : carregando ? (
          <p className="painel painel-centro">Carregando seu carrinho…</p>
        ) : itens.length === 0 || !carrinho ? (
          <section className="painel painel-centro">
            <h2>Seu carrinho está vazio</h2>
            <p>Escolha algo gostoso no cardápio.</p>
            <Link className="botao-primario" to="/#cardapio">
              Ver cardápio
            </Link>
          </section>
        ) : (
          <div className="carrinho-layout">
            <section aria-label="Itens do carrinho">
              <ul className="lista-itens">
                {itens.map(item => {
                  const imagem = produtos.find(p => p.id === item.idProduto)?.imagem
                  return (
                    <li className="item-carrinho" key={item.idItem}>
                      <img
                        src={imagem ?? 'https://placehold.co/160x160?text=Item'}
                        alt=""
                        onError={e => {
                          e.currentTarget.src = 'https://placehold.co/160x160?text=Item'
                        }}
                      />

                      <div className="item-info">
                        <h3>{item.nomeProduto}</h3>
                        <span className="item-unitario">
                          {formatarCentavos(item.precoUnitarioCentavos)} cada
                        </span>
                      </div>

                      <div className="quantidade" role="group" aria-label={`Quantidade de ${item.nomeProduto}`}>
                        <button
                          type="button"
                          disabled={ocupado || item.quantidade <= 1}
                          onClick={() => agir(alterarQuantidade(item.idItem, item.quantidade - 1))}
                          aria-label="Diminuir quantidade"
                        >
                          −
                        </button>
                        <output aria-live="polite">{item.quantidade}</output>
                        <button
                          type="button"
                          disabled={ocupado || item.quantidade >= QUANTIDADE_MAXIMA}
                          onClick={() => agir(alterarQuantidade(item.idItem, item.quantidade + 1))}
                          aria-label="Aumentar quantidade"
                        >
                          +
                        </button>
                      </div>

                      <strong className="item-total">
                        {formatarCentavos(item.precoUnitarioCentavos * item.quantidade)}
                      </strong>

                      <button
                        type="button"
                        className="botao-link"
                        disabled={ocupado}
                        onClick={() => agir(remover(item.idItem))}
                        aria-label={`Remover ${item.nomeProduto}`}
                      >
                        Remover
                      </button>
                    </li>
                  )
                })}
              </ul>

              {confirmandoEsvaziar ? (
                <div className="confirmar-esvaziar" role="alertdialog" aria-label="Confirmar">
                  <span>Remover todos os itens do carrinho?</span>
                  <button type="button" className="botao-perigo" onClick={confirmarEsvaziar}>
                    Sim, esvaziar
                  </button>
                  <button type="button" className="botao-link" onClick={() => setConfirmandoEsvaziar(false)}>
                    Cancelar
                  </button>
                </div>
              ) : (
                <button
                  type="button"
                  className="botao-link"
                  disabled={ocupado}
                  onClick={() => setConfirmandoEsvaziar(true)}
                >
                  Esvaziar carrinho
                </button>
              )}
            </section>

            <aside className="painel resumo" aria-label="Resumo do pedido">
              <h2>Resumo</h2>
              <ResumoValores carrinho={carrinho} />

              {erro && (
                <p className="mensagem-erro" role="alert">
                  {erro}
                </p>
              )}

              <button
                type="button"
                className="botao-primario"
                disabled={ocupado}
                onClick={() => navigate('/checkout')}
              >
                Finalizar compra
              </button>
              <Link className="botao-link" to="/#cardapio">
                Continuar comprando
              </Link>
            </aside>
          </div>
        )}

        {autenticado && !carregando && itens.length === 0 && erro && (
          <p className="mensagem-erro" role="alert">
            {erro}
          </p>
        )}
      </main>
    </>
  )
}
