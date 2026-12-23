// src/stores/user.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import Api from '@/api'
import type { User, LoginRequest, LoginResponse } from '@/api/types'

export const useUserStore = defineStore('user', () => {
  // 状态
  const user = ref<User | null>(null)
  const token = ref<string>(localStorage.getItem('token') || '')
  const users = ref<User[]>([])
  const loading = ref(false)

  // getter
  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => user.value?.username || '')
  const userCount = computed(() => users.value.length)

  // actions
  const login = async (loginData: LoginRequest): Promise<LoginResponse> => {
    loading.value = true
    try {
      const response = await Api.user.login(loginData)
      
      if (response.success) {
        // 更新状态
        token.value = response.token
        user.value = response.user
        
        // 保存到 localStorage
        localStorage.setItem('token', response.token)
        
        console.log('✅ 登录成功:', response.user)
        return response
      } else {
        throw new Error(response.message)
      }
    } finally {
      loading.value = false
    }
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    console.log('👋 已退出登录')
  }

  const fetchUsers = async () => {
    loading.value = true
    try {
      const response = await Api.user.getUsers()
      users.value = response.data
      console.log(`📋 获取到 ${users.value.length} 个用户`)
    } finally {
      loading.value = false
    }
  }

  const addUser = async (userData: Omit<User, 'id'>) => {
    loading.value = true
    try {
      const response = await Api.user.addUser(userData)
      users.value.push(response.data)
      console.log('➕ 添加用户成功:', response.data)
      return response.data
    } finally {
      loading.value = false
    }
  }

  return {
    // 状态
    user,
    token,
    users,
    loading,
    
    // getter
    isLoggedIn,
    username,
    userCount,
    
    // actions
    login,
    logout,
    fetchUsers,
    addUser
  }
})
