import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  preview: {
    // Only used by "npm run preview": forwards /api to the Spring Boot application
    proxy: {
      '/api': {
        target: 'http://localhost:8090',
        changeOrigin: false,   // the address of the page stays the same for the API
      },
    },
  },
})
