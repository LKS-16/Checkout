// Servidor falso do Carrinho (8080) e dos Pedidos (8008), só para testar o frontend
// sem Catálogo, Pagamentos e Identidade. Aceita qualquer token, exceto "expirado" (401).
// Cartões de teste: final 0002 = recusado | final 0503 = pagamento indisponível (pendente)
import { createServer } from 'node:http'
import { randomUUID } from 'node:crypto'

const CATALOGO = { 1: ['Burger da Casa', 2890], 2: ['Cheddar Bacon', 3290], 3: ['Pizza Margherita', 3990],
  4: ['Pizza Calabresa', 4290], 5: ['Suco de Laranja', 800], 6: ['Refrigerante', 600], 7: ['Brownie', 1200], 8: ['Açaí', 1600] }

let carrinho = null
let proximoItem = 1
const pedidos = new Map()

const montar = c => c && {
  ...c,
  subtotal: c.itens.reduce((t, i) => t + i.precoUnitarioCentavos * i.quantidade, 0),
  total: c.itens.reduce((t, i) => t + i.precoUnitarioCentavos * i.quantidade, 0) - c.descontoCentavos,
}

function servidor(porta, tratar) {
  createServer(async (req, res) => {
    const enviar = (status, corpo) => {
      res.writeHead(status, { 'Content-Type': 'application/json' })
      res.end(JSON.stringify(corpo))
    }
    const erro = (status, mensagem) => enviar(status, { erro: true, mensagem })

    const token = (req.headers.authorization ?? '').replace('Bearer ', '')
    if (!token || token === 'expirado') return enviar(401, { erro: true, mensagem: 'Token inválido' })

    let corpo = {}
    const partes = []
    for await (const parte of req) partes.push(parte)
    if (partes.length) corpo = JSON.parse(Buffer.concat(partes).toString())

    const url = new URL(req.url, 'http://x')
    console.log(`[${porta}] ${req.method} ${url.pathname}${url.search}`)
    await new Promise(r => setTimeout(r, 150)) // latência para ver os estados "ocupado"
    tratar(req.method, url, corpo, enviar, erro)
  }).listen(porta, () => console.log(`mock na porta ${porta}`))
}

servidor(8080, (metodo, url, corpo, enviar, erro) => {
  const rota = url.pathname
  const idItem = Number(rota.split('/')[3])
  if (rota === '/carrinhos' && metodo === 'GET')
    return carrinho ? enviar(200, montar(carrinho)) : erro(404, 'Carrinho não encontrado!')
  if (rota === '/carrinhos' && metodo === 'POST') {
    if (carrinho) return erro(409, 'Usuário já possui um carrinho!')
    carrinho = { idCarrinho: randomUUID(), idRestaurante: Number(url.searchParams.get('idRestaurante')),
      codigoCupom: null, descontoCentavos: 0, itens: [] }
    return enviar(201, montar(carrinho))
  }
  if (!carrinho) return erro(404, 'Carrinho não encontrado!')
  if (rota === '/carrinhos/itens' && metodo === 'POST') {
    const produto = CATALOGO[corpo.idProduto]
    if (!produto) return erro(404, 'Produto não encontrado no Catálogo!')
    const existente = carrinho.itens.find(i => i.idProduto === corpo.idProduto)
    if (existente) existente.quantidade += corpo.quantidade
    else carrinho.itens.push({ idItem: proximoItem++, idProduto: corpo.idProduto, nomeProduto: produto[0],
      precoUnitarioCentavos: produto[1], quantidade: corpo.quantidade })
    return enviar(201, montar(carrinho))
  }
  if (rota === '/carrinhos/itens' && metodo === 'DELETE') { carrinho.itens = []; return enviar(200, montar(carrinho)) }
  const item = carrinho.itens.find(i => i.idItem === idItem)
  if (rota.startsWith('/carrinhos/itens/')) {
    if (!item) return erro(404, 'Item não encontrado no carrinho!')
    if (metodo === 'PUT') {
      if (!(corpo.quantidade > 0)) return erro(400, 'A quantidade deve ser maior que zero!')
      item.quantidade = corpo.quantidade
    } else carrinho.itens = carrinho.itens.filter(i => i !== item)
    return enviar(200, montar(carrinho))
  }
  erro(404, 'Rota não encontrada')
})

function pagar(pedido, dados, erro) {
  const final = (dados.cartao?.numero ?? '').slice(-4)
  if (final === '0503') return 'pendente_pagamento'
  if (final === '0002') { pedido.status = 'pagamento_recusado'; return erro(422, 'Pagamento recusado pela instituição financeira.') }
  pedido.status = 'pago'
  return 'pago'
}

servidor(8008, (metodo, url, corpo, enviar, erro) => {
  const [, , a, b] = url.pathname.split('/')
  if (a === 'checkout' && metodo === 'POST') {
    if (!carrinho?.itens.length) return erro(422, 'O carrinho está vazio!')
    if (corpo.metodo === 'cartao_credito' && !corpo.cartao) return erro(422, 'Os dados do cartão são obrigatórios!')
    const pedido = { id: randomUUID(), restaurante_id: String(carrinho.idRestaurante),
      valor_total_centavos: montar(carrinho).total, status: 'pendente_pagamento' }
    pedidos.set(pedido.id, pedido)
    if (pagar(pedido, corpo, erro) === undefined) return
    return enviar(201, { pedidoId: pedido.id, status: pedido.status, valorTotalCentavos: pedido.valor_total_centavos })
  }
  const pedido = pedidos.get(a)
  if (!pedido) return erro(404, 'Pedido não encontrado!')
  if (b === 'pagamento' && metodo === 'POST') {
    if (pedido.status !== 'pendente_pagamento') return erro(422, 'Somente pedidos pendentes podem ser pagos novamente.')
    pedido.status = 'pago'
    return enviar(200, { pedidoId: pedido.id, status: pedido.status, valorTotalCentavos: pedido.valor_total_centavos })
  }
  enviar(200, pedido)
})
