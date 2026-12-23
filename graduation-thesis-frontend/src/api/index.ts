import axios from 'axios'
import type { LoginRequest, LoginResponse, User } from './types'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || (import.meta.env.DEV ? '/api' : 'http://127.0.0.1:8080/api'),
  timeout: 5000,
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = 'Bearer ' + token
  return config
})

export const testConnect = async () => (await api.get('/projects/statistics')).data

export default {
  testConnection: testConnect,
  user: {
    async login(data: LoginRequest): Promise<LoginResponse> {
      const { data: result } = await api.post<User & { token: string }>('/users/login', data)
      const { token, ...user } = result
      if (!token) throw new Error('登录响应缺少凭证')
      return { success: true, token, user }
    },
    getUsers: () => api.get<User[]>('/users'),
    addUser: (data: Omit<User, 'id'>) => api.post<User>('/users/register', data),
  },
}
