import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  // 添加服务器配置
  server: {
    host: '127.0.0.1',
    port: 5173,    // 端口号
    open: true,    // 启动时自动打开浏览器
    cors: true,    // 允许跨域

    // 代理配置 - 解决开发环境跨域问题
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8080',    // 后端服务器地址
        changeOrigin: true,    // 允许跨域
        // 不需要 rewrite，直接转发 /api 到后端的 /api
        secure: false,    // 如果是https, 需要设为false
      }
    }
  }  // 注意：这里server对象结束
})
