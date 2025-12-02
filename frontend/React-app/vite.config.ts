import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    allowedHosts: [
      "5173--main--splitt-share--chzhao.coder.scss.tcd.ie"
    ],
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
    host: true,
    watch: {
      // Use polling for environments with limited file watchers (like Coder)
      usePolling: true,
      interval: 1000,
    },
  }
})
