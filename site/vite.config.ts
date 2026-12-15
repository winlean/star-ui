import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'
import { browserTargets } from '../web/src/browser-targets'

export default defineConfig({
  plugins: [vue(), tailwindcss()],
  build: { target: browserTargets, cssTarget: browserTargets },
  server: {
    // @star/ui 通过 file: 链接到 ../web，需要放行上级目录才能读到源码与生成物。
    fs: { allow: ['..'] }
  }
})
