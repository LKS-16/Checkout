import { useState, type FormEvent } from 'react'
import { useCarrinho } from '../context/CarrinhoContext'

// Provisório: o login real é do serviço de Identidade. Enquanto não houver
// tela de login integrada, cole aqui o JWT emitido por ele.
export default function EntrarComToken() {
  const { entrar } = useCarrinho()
  const [valor, setValor] = useState('')

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    if (valor.trim()) entrar(valor)
  }

  return (
    <section className="painel painel-centro">
      <h2>Entre para continuar</h2>
      <p>Cole o token (JWT) emitido pelo serviço de Identidade.</p>
      <form className="form-token" onSubmit={enviar}>
        <input
          type="password"
          value={valor}
          onChange={e => setValor(e.target.value)}
          placeholder="Token de acesso"
          aria-label="Token de acesso"
        />
        <button className="botao-primario" type="submit">
          Entrar
        </button>
      </form>
    </section>
  )
}
