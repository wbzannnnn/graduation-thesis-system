import axios, { type AxiosResponse } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

// 环境变量区分（可选，也可保留原常量）
// 开发环境使用相对路径（利用 Vite 代理），生产环境使用绝对路径
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 
  (import.meta.env.DEV ? '/api' : 'http://127.0.0.1:8080/api')
const API_TIMEOUT = 10000

// 创建 axios 实例
const request = axios.create({
  baseURL: API_BASE_URL,
  timeout: API_TIMEOUT,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true, // 关键：适配后端 allowCredentials=true
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    // 添加认证 token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    // 为 GET 请求添加时间戳防止缓存
    if (config.method?.toLowerCase() === 'get') {
      config.params = {
        ...config.params,
        _t: Date.now(),
      }
    }

    return config
  },
  (error) => {
    console.error('❌ 请求拦截器错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器 - 简化版本
request.interceptors.response.use(
  (response: AxiosResponse) => {
    // 优化：直接返回响应体，简化前端调用
    return response.data
  },
  (error) => {
    console.error('❌ 响应错误:', {
      url: error.config?.url,
      status: error.response?.status,
      message: error.message
    })

    // 处理网络错误
    if (error.code === 'ECONNABORTED' || error.message === 'Network Error' || error.message?.includes('timeout')) {
      const errorMsg = error.code === 'ECONNABORTED' 
        ? '请求超时，请检查后端服务是否正常运行'
        : '无法连接到服务器，请检查：\n1. 后端服务是否启动（端口 8080）\n2. 网络连接是否正常\n3. Vite 代理配置是否正确'
      ElMessage.error(errorMsg)
    } else if (error.response) {
      // 服务器返回了错误状态码
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          ElMessageBox.confirm(
            '登录已过期，请重新登录',
            '确认退出',
            {
              confirmButtonText: '重新登录',
              cancelButtonText: '取消',
              type: 'warning',
            }
          ).then(() => {
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            window.location.href = '/login'
          })
          break
        case 403:
          ElMessage.error('没有权限执行此操作')
          break
        case 404:
          const notFoundMsg = `请求的资源不存在 (${error.config?.url || '未知路径'})\n请检查：\n1. 后端服务是否启动\n2. 接口路径是否正确\n3. Vite 代理配置是否正确`
          ElMessage.error(notFoundMsg)
          console.error('404 错误详情:', {
            url: error.config?.url,
            baseURL: error.config?.baseURL,
            fullUrl: `${error.config?.baseURL}${error.config?.url}`,
            method: error.config?.method
          })
          break
        case 400:
          // 400 错误通常包含详细的错误信息
          const errorMessage = data?.message || data?.msg || '请求参数错误，请检查输入'
          ElMessage.error(errorMessage)
          break
        case 500:
          ElMessage.error('服务器内部错误，请稍后重试')
          break
        default:
          ElMessage.error(data?.message || data?.msg || `请求失败: ${status}`)
      }
    } else {
      ElMessage.error('未知错误，请稍后重试')
    }

    return Promise.reject(error)
  }
)

export default request
