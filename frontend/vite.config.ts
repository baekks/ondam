import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// 개발 중에는 /api, /ws 요청을 Spring Boot(8080)로 넘겨서 CORS 설정 없이 개발합니다.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/ws': { target: 'http://localhost:8080', ws: true },
    },
  },
})
