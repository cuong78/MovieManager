// vite.config.ts
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({
    plugins: [react(), tailwindcss()],
    base: "./",
      build: {
    outDir: 'dist'
  },
    server: {
        proxy: {
            '/api': {
                target: 'http://76.13.212.30:6868/',
                changeOrigin: true,
                secure: false,
            }
        },
    }
})
