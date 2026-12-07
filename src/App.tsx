import { Route, Routes } from 'react-router-dom'
import Carrinho from './paginas/Carrinho'
import Checkout from './paginas/Checkout'
import Home from './paginas/Home'
import PedidoConfirmado from './paginas/PedidoConfirmado'
import './App.css'
import './paginas.css'

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/carrinho" element={<Carrinho />} />
      <Route path="/checkout" element={<Checkout />} />
      <Route path="/pedido/:id" element={<PedidoConfirmado />} />
    </Routes>
  )
}
