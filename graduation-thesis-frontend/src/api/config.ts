// API 基础配置
export const API_CONFIG = {
  // 基础 URL - 开发环境使用模拟数据，生产环境替换为真实 API
  BASE_URL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  
  // 请求超时时间
  TIMEOUT: 10000,
  
  // 请求重试次数
  RETRY_COUNT: 2,
  
  // 请求重试延迟
  RETRY_DELAY: 1000,
  
  // 模拟数据延迟（毫秒）- 如果你打算用模拟数据，可以保留，否则可以删除
  MOCK_DELAY: 800,
}

// ... 其余代码保持不变
