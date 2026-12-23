// src/api/user.ts
import request from '@/utils/request'

// 注册请求类型
export interface RegisterRequest {
  username: string
  password: string
  name: string  // 后端使用 name 字段，不是 realName
  role: string  // STUDENT, TEACHER, ADMIN
  studentId?: string  // 学号字段（可选，学生角色时必填）
}

// 注册响应类型
export interface RegisterResponse {
  id?: number
  username?: string
  name?: string
  role?: string
  message?: string
  success?: boolean
}

// 登录请求类型
export interface LoginRequest {
  username: string
  password: string
  role?: string
}

// 登录响应类型
export interface LoginResponse {
  studentId?: string
  teacherId?: string
  major?: string
  email?: string
  phone?: string
  token?: string
  id?: number
  username?: string
  name?: string
  role?: string
  success?: boolean
  message?: string
}

// 用户注册
export const register = async (data: RegisterRequest): Promise<RegisterResponse> => {
  return request.post('/users/register', data)
}

// 用户登录
export const login = async (data: LoginRequest): Promise<LoginResponse> => {
  return request.post('/users/login', data)
}
