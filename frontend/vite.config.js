import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

function ignorarNavegacao(req) {
  const aceitaHtml =
      req.headers.accept?.includes('text/html');

  if (req.method === 'GET' && aceitaHtml) {
    return '/index.html';
  }
}

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/talhoes': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        bypass: ignorarNavegacao,
      },
      '/defensivos': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        bypass: ignorarNavegacao,
      },
      '/aplicacoes': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        bypass: ignorarNavegacao,
      },
      '/colheitas': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        bypass: ignorarNavegacao,
      },
      '/usuarios': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        bypass: ignorarNavegacao,
      },
      '/lotes': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
