import { defineConfig, loadEnv } from 'vite'
import { resolve } from 'node:path'
import { readdirSync } from 'node:fs'

const root = process.cwd()

const pages = Object.fromEntries(
  readdirSync(root, { recursive: true })
    .filter((f) => f.endsWith('.html'))
    .filter((f) => !/^src[\\/](components|pages[\\/]views)[\\/]/.test(f))
    .filter((f) => !/(^|[\\/])(node_modules|dist)[\\/]/.test(f))
    .map((f) => [
      f.replace(/\.html$/, '').replace(/[\\/]/g, '-'),
      resolve(root, f),
    ])
)

export default defineConfig(({ mode }) => {
  const { AVANZA_API_TARGET = 'http://localhost:8080' } = loadEnv(mode, root, 'AVANZA_')
  const proxy = { '/api': { target: AVANZA_API_TARGET, changeOrigin: true } }
  return {
    server: { proxy },
    preview: { proxy },
    build: {
      rollupOptions: { input: pages },
    },
  }
})
