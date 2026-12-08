import { useState } from 'react'
import Cabecalho from '../components/Cabecalho'
import { useCarrinho } from '../context/CarrinhoContext'
import { produtos } from '../produtos.ts'

const categorias = ['Todos', 'Hambúrgueres', 'Pizzas', 'Bebidas', 'Sobremesas']

function formatarPreco(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

export default function Home() {
  const { adicionarProduto, ocupado, autenticado } = useCarrinho()
  const [categoriaAtiva, setCategoriaAtiva] = useState('Todos')
  const [aviso, setAviso] = useState('')

  const produtosFiltrados =
    categoriaAtiva === 'Todos'
      ? produtos
      : produtos.filter(produto => produto.categoria === categoriaAtiva)

  function mostrarAviso(texto: string) {
    setAviso(texto)
    window.setTimeout(() => setAviso(''), 2600)
  }

  async function adicionarAoCarrinho(idProduto: number) {
    const produto = produtos.find(item => item.id === idProduto)
    if (!produto) return

    if (!autenticado) {
      mostrarAviso('Entre na sua conta para adicionar itens.')
      return
    }

    const erro = await adicionarProduto(idProduto)
    mostrarAviso(erro ?? `${produto.nome} adicionado ao carrinho!`)
  }

  return (
    <>
      <Cabecalho />

      <main>
        <section className="hero" id="inicio">
          <div className="hero-conteudo">
            <span>SEU DELIVERY FAVORITO</span>
            <h1>Seu próximo pedido começa aqui!</h1>
            <p>
              Escolha seus pratos favoritos e aproveite.
            </p>
            <a href="#cardapio" className="botao-hero">
              Ver cardápio
            </a>
          </div>
        </section>

        <section className="secao-cardapio" id="cardapio">
          <div className="titulo-secao">
            <span>FEITO PARA VOCÊ</span>
            <h2>Nosso cardápio</h2>
            <p>Escolha o que deseja pedir hoje.</p>
          </div>

          <div className="filtros">
            {categorias.map(categoria => (
              <button
                key={categoria}
                className={
                  categoriaAtiva === categoria
                    ? 'filtro ativo'
                    : 'filtro'
                }
                onClick={() => setCategoriaAtiva(categoria)}
              >
                {categoria}
              </button>
            ))}
          </div>

          <div className="lista-produtos">
            {produtosFiltrados.map(produto => (
              <article className="produto" key={produto.id}>
                <img
                  className="produto-imagem"
                  src={produto.imagem}
                  alt={produto.nome}
                  loading="lazy"
                  onError={evento => {
                    evento.currentTarget.src =
                      'https://placehold.co/600x400?text=Produto';
                  }}
                />

                <div className="produto-info">
                  <span className="produto-categoria">
                    {produto.categoria}
                  </span>

                  <h3>{produto.nome}</h3>

                  <p className="produto-descricao">
                    {produto.descricao}
                  </p>

                  <div className="produto-rodape">
                    <span className="preco">
                      {formatarPreco(produto.preco)}
                    </span>

                    <button
                      className="botao-adicionar"
                      type="button"
                      disabled={ocupado}
                      onClick={() =>
                        adicionarAoCarrinho(produto.id)
                      }
                      aria-label={`Adicionar ${produto.nome} ao carrinho`}
                    >
                      +
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </section>

        <section className="sobre" id="sobre">
          <h2>Sobre nós</h2>
          <p>
            Uma experiência prática para escolher seus
            produtos favoritos e fazer seu pedido.
          </p>
        </section>
      </main>

      <footer>
        <p>Delícia Delivery - Projeto Checkout</p>
      </footer>

      {aviso && (
        <div className="aviso visivel" role="status">
          {aviso}
        </div>
      )}
    </>
  )
}
