
import { useState } from 'react';
import { produtos } from './produtos.ts';
import './App.css';

const categorias = [
  'Todos',
  'Hambúrgueres',
  'Pizzas',
  'Bebidas',
  'Sobremesas'
];

interface ItemCarrinho {
  id: number;
  nome: string;
  preco: number;
  imagem: string;
  quantidade: number;
}

function obterCarrinho(): ItemCarrinho[] {
  try {
    return JSON.parse(
      localStorage.getItem('checkout-cart') || '[]'
    );
  } catch {
    return [];
  }
}

function App() {
  const [categoriaAtiva, setCategoriaAtiva] = useState('Todos');

  const [quantidadeCarrinho, setQuantidadeCarrinho] = useState(() =>
    obterCarrinho().reduce(
      (total, item) => total + item.quantidade,
      0
    )
  );

  const [aviso, setAviso] = useState('');

  const produtosFiltrados =
    categoriaAtiva === 'Todos'
      ? produtos
      : produtos.filter(
          produto => produto.categoria === categoriaAtiva
        );

  function formatarPreco(valor: number): string {
    return valor.toLocaleString('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    });
  }

  function adicionarAoCarrinho(idProduto: number) {
    const produto = produtos.find(
      item => item.id === idProduto
    );

    if (!produto) return;

    const carrinho = obterCarrinho();

    const itemExistente = carrinho.find(
      item => item.id === idProduto
    );

    if (itemExistente) {
      itemExistente.quantidade += 1;
    } else {
      carrinho.push({
        id: produto.id,
        nome: produto.nome,
        preco: produto.preco,
        imagem: produto.imagem,
        quantidade: 1
      });
    }

    localStorage.setItem(
      'checkout-cart',
      JSON.stringify(carrinho)
    );

    const novaQuantidade = carrinho.reduce(
      (total, item) => total + item.quantidade,
      0
    );

    setQuantidadeCarrinho(novaQuantidade);
    setAviso(`${produto.nome} adicionado ao carrinho!`);

    window.dispatchEvent(
      new CustomEvent('checkout:cart-updated', {
        detail: { carrinho }
      })
    );

    window.setTimeout(() => {
      setAviso('');
    }, 2200);
  }

  return (
    <>
      <header className="cabecalho">
        <a href="/" className="logo">
          Delícia Delivery
        </a>

        <nav>
          <a href="#inicio">Início</a>
          <a href="#cardapio">Cardápio</a>
          <a href="#sobre">Sobre</a>
          <a href="/carrinho.html" className="link-carrinho">
            Carrinho ({quantidadeCarrinho})
          </a>
        </nav>
      </header>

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
  );
}

export default App;
