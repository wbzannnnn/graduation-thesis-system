<!-- src/components/TestConnection.vue -->
<template>
  <div class="test-container">
    <h2>🔗 前后端连接测试</h2>
    
    <div class="status-card">
      <h3>后端状态</h3>
      <div class="status-indicator" :class="backendStatus">
        {{ backendStatus === 'connected' ? '✅ 连接正常' : 
           backendStatus === 'connecting' ? '🔄 连接中...' : '❌ 连接失败' }}
      </div>
      <button @click="testBackend" :disabled="isTesting">
        {{ isTesting ? '测试中...' : '测试后端连接' }}
      </button>
    </div>
    
    <div class="login-card">
      <h3>登录测试</h3>
      <div class="form-group">
        <input v-model="loginData.username" placeholder="用户名" />
        <input v-model="loginData.password" type="password" placeholder="密码" />
      </div>
      <button @click="handleLogin" :disabled="isLoggingIn">
        {{ isLoggingIn ? '登录中...' : '登录' }}
      </button>
      <div v-if="loginResult" class="result-box">
        {{ loginResult }}
      </div>
    </div>
    
    <div class="data-card">
      <h3>数据操作</h3>
      <div class="button-group">
        <button @click="getUsers">获取用户列表</button>
        <button @click="addTestUser">添加测试用户</button>
        <button @click="testOtherApis">测试其他接口</button>
      </div>
      
      <div v-if="users.length > 0" class="user-list">
        <h4>用户列表 ({{ users.length }} 个)</h4>
        <ul>
          <li v-for="user in users" :key="user.id">
            {{ user.username }} ({{ user.email }})
          </li>
        </ul>
      </div>
    </div>
    
    <div class="debug-card" v-if="debugInfo">
      <h3>调试信息</h3>
      <pre>{{ debugInfo }}</pre>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import Api from '@/api'
import { useUserStore } from '@/stores/user'
import type { User } from '@/api/types'

// 状态
const backendStatus = ref<'idle' | 'connecting' | 'connected' | 'error'>('idle')
const isTesting = ref(false)
const isLoggingIn = ref(false)
const loginResult = ref('')
const debugInfo = ref<any>(null)

// 用户数据
const userStore = useUserStore()
const users = ref<User[]>([])

// 登录表单
const loginData = reactive({
  username: 'admin',
  password: ''
})

// 测试后端连接
const testBackend = async () => {
  isTesting.value = true
  backendStatus.value = 'connecting'
  
  try {
    const response = await Api.testConnection()
    backendStatus.value = 'connected'
    debugInfo.value = response
    console.log('✅ 后端连接成功:', response)
  } catch (error) {
    backendStatus.value = 'error'
    debugInfo.value = error
    console.error('❌ 后端连接失败:', error)
  } finally {
    isTesting.value = false
  }
}

// 登录
const handleLogin = async () => {
  isLoggingIn.value = true
  
  try {
    const result = await userStore.login(loginData)
    loginResult.value = `登录成功！欢迎 ${result.user.username}`

  } catch (error: any) {
    loginResult.value = `登录失败: ${error.message}`
    console.error('❌ 登录失败:', error)
  } finally {
    isLoggingIn.value = false
  }
}

// 获取用户列表
const getUsers = async () => {
  try {
    await userStore.fetchUsers()
    users.value = userStore.users
    console.log('📋 用户列表:', users.value)
  } catch (error) {
    console.error('❌ 获取用户失败:', error)
  }
}

// 添加测试用户
const addTestUser = async () => {
  const newUser = {
    username: `test_${Date.now()}`,
    email: `test${Date.now()}@example.com`,
    age: Math.floor(Math.random() * 50) + 18
  }
  
  try {
    const addedUser = await userStore.addUser(newUser)
    console.log('➕ 添加用户成功:', addedUser)
  } catch (error) {
    console.error('❌ 添加用户失败:', error)
  }
}

// 测试其他接口
const testOtherApis = async () => {
  try {
    const [statistics, users] = await Promise.all([Api.testConnection(), Api.user.getUsers()])
    debugInfo.value = { statistics, userCount: users.data.length }
  } catch (error) {
    console.error('❌ 其他接口测试失败:', error)
  }
}

// 组件挂载时自动测试连接
onMounted(() => {
  testBackend()
})
</script>

<style scoped>
.test-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.status-card, .login-card, .data-card, .debug-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.status-indicator {
  padding: 8px 12px;
  border-radius: 4px;
  margin: 10px 0;
  font-weight: bold;
}

.status-indicator.connected {
  background-color: #d4edda;
  color: #155724;
}

.status-indicator.connecting {
  background-color: #fff3cd;
  color: #856404;
}

.status-indicator.error {
  background-color: #f8d7da;
  color: #721c24;
}

.form-group {
  display: flex;
  gap: 10px;
  margin: 10px 0;
}

.form-group input {
  flex: 1;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

button {
  padding: 10px 20px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin: 5px;
}

button:hover:not(:disabled) {
  background-color: #0056b3;
}

button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.button-group {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 10px 0;
}

.result-box {
  margin-top: 10px;
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.user-list {
  margin-top: 15px;
}

.user-list ul {
  list-style: none;
  padding: 0;
}

.user-list li {
  padding: 8px;
  border-bottom: 1px solid #eee;
}

.debug-card pre {
  background-color: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  font-size: 12px;
}
</style>
