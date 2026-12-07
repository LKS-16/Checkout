import type { Carrinho } from '../types'
import { formatarCentavos } from '../lib/formato'

export default function ResumoValores({ carrinho }: { carrinho: Carrinho }) {
  return (
    <dl className="resumo-valores">
      <div>
        <dt>Subtotal</dt>
        <dd>{formatarCentavos(carrinho.subtotal)}</dd>
      </div>
      {carrinho.descontoCentavos > 0 && (
        <div className="desconto">
          <dt>Desconto{carrinho.codigoCupom ? ` (${carrinho.codigoCupom})` : ''}</dt>
          <dd>− {formatarCentavos(carrinho.descontoCentavos)}</dd>
        </div>
      )}
      <div className="total">
        <dt>Total</dt>
        <dd>{formatarCentavos(carrinho.total)}</dd>
      </div>
    </dl>
  )
}
