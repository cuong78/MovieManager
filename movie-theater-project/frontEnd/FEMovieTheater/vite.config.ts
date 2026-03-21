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
    port: 3939,
    proxy: {
      '/api': {
        target: 'http://localhost:6868/',
        changeOrigin: true,
        secure: false,
      },
      '/oauth2': {
        target: 'http://localhost:6868/',
        changeOrigin: true,
        secure: false,
      },
      '/login/oauth2': {
        target: 'http://localhost:6868/',
        changeOrigin: true,
        secure: false,
      },
      '/users': {
        target: 'http://localhost:6868/',
        changeOrigin: true,
        secure: false,
      },
      '/swagger-ui': {
        target: 'http://localhost:6868/',
        changeOrigin: true,
        secure: false,
      },
      '/v3/api-docs': {
        target: 'http://localhost:6868/',
        changeOrigin: true,
        secure: false,
      },
      '/bank': {
        target: 'http://localhost:6868/',
        changeOrigin: true,
        secure: false,
      }
    },
  }
})
