export type { LoginRequest } from './user'

export interface User {
  id: number
  username: string
  email?: string
  name?: string
  role?: string
}

export interface LoginResponse {
  success: boolean
  token: string
  user: User
  message?: string
}
