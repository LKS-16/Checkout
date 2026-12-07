import { Link } from 'react-router-dom'
import { useCarrinho } from '../context/CarrinhoContext'

export default function Cabecalho() {
  const { quantidadeTotal } = useCarrinho()

  return (
    <header className="cabecalho">
      <Link to="/" className="logo">
        Delícia Delivery
      </Link>

      <nav>
        <a href="/#inicio">Início</a>
        <a href="/#cardapio">Cardápio</a>
        <a href="/#sobre">Sobre</a>
        <Link to="/carrinho" className="link-carrinho">
          Carrinho ({quantidadeTotal})
        </Link>
      </nav>
    </header>
  )
}
