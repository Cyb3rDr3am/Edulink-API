import { defineConfig } from 'vitest/config'
import react from '@vitejs/plugin-react'

// ⚠️ Aucun port 3000 nulle part : dev = 5173, preview = 4180, tests vitest = jsdom (aucun port).
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      // En dev, /api est proxifié vers l'API Quarkus (évite tout souci de CORS
      // et permet de lire le header Authorization de rafraîchissement du token).
      '/api': {
        target: process.env.VITE_API_TARGET ?? 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  preview: {
    port: 4180,
    strictPort: true,
    proxy: {
      '/api': {
        target: process.env.VITE_API_TARGET ?? 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: './src/test/setup.ts',
    css: false,
  },
})
