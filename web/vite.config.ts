import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { browserTargets } from './src/browser-targets'

export default defineConfig({
  plugins: [vue()],
  build: {
    target: browserTargets,
    cssTarget: browserTargets,
    lib: {
      entry: 'src/index.ts',
      formats: ['es'],
      fileName: () => 'index.js'
    },
    rollupOptions: {
      external: ['vue']
    }
  }
})
