import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')

  // Em desenvolvimento o navegador chama /api/carrinho e /api/pedidos (mesma
  // origem do Vite) e o proxy repassa para os serviços. Assim não depende de
  // CORS nos backends. Para apontar para outro host, use um arquivo .env.local.
  const carrinho = env.CARRINHO_URL || 'http://localhost:8080'
  const pedidos = env.PEDIDOS_URL || 'http://localhost:8008'

  return {
    plugins: [react()],
    server: {
      proxy: {
        '/api/carrinho': {
          target: carrinho,
          changeOrigin: true,
          rewrite: path => path.replace(/^\/api\/carrinho/, '/carrinhos'),
        },
        '/api/pedidos': {
          target: pedidos,
          changeOrigin: true,
          rewrite: path => path.replace(/^\/api\/pedidos/, '/pedidos'),
        },
      },
    },
  }
})
