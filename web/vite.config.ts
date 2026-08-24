import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  // GitHub Pages serves this project site from /CWMI-Submission/.
  // Local dev/preview stays at root.
  base: process.env.GITHUB_ACTIONS ? '/CWMI-Submission/' : '/',
  server: { host: true, allowedHosts: true },
  preview: { host: true, allowedHosts: true },
  build: { target: 'es2020', sourcemap: false },
})
