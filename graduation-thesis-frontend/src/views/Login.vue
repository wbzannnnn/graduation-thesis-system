<template>
  <div class="login-page">
    <div class="login-card">
      <div class="card-header">
        <h2>毕业设计选题系统</h2>
        <p>请登录您的账号</p>
      </div>

      <el-form ref="loginFormRef"
               :model="loginForm"
               :rules="loginRules"
               label-width="80px"
               class="login-form">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username"
                    placeholder="请输入用户名"
                    prefix-icon="User"
                    clearable></el-input>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password"
                    type="password"
                    placeholder="请输入密码"
                    prefix-icon="Lock"
                    show-password
                    clearable></el-input>
        </el-form-item>

        <el-form-item label="用户角色" prop="role">
          <el-select v-model="loginForm.role"
                     placeholder="请选择登录角色"
                     prefix-icon="UserFilled"
                     style="width: 100%">
            <el-option label="学生" value="STUDENT"></el-option>
            <el-option label="教师" value="TEACHER"></el-option>
            <el-option label="管理员" value="ADMIN"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item class="button-group">
          <el-button type="primary"
                     @click="handleLogin"
                     :loading="loading"
                     size="large"
                     style="width: 100%; margin-bottom: 15px;">
            登录
          </el-button>
          <div class="register-link">
            <span>没有账号？</span>
            <el-link type="primary" @click="goToRegister">立即注册</el-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive } from 'vue'
  import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
  import { useRouter } from 'vue-router'
  import { login as loginApi, type LoginRequest } from '@/api/user'

  // 定义接口（适配后端实际返回格式）
  interface LoginForm {
    username: string
    password: string
    role: string
  }

  // 路由实例
  const router = useRouter()

  // 状态管理（修复TS语法：去掉多余空格）
  const loading = ref<boolean>(false)
  const loginFormRef = ref<FormInstance>()

  // 登录表单数据
  const loginForm = reactive<LoginForm>({
    username: '',
    password: '',
    role: ''
  })

  // 表单验证规则
  const loginRules = reactive<FormRules<LoginForm>>({
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
      { min: 2, max: 50, message: '用户名长度为2-50位', trigger: 'blur' }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, max: 100, message: '密码长度为6-100位', trigger: 'blur' }
    ],
    role: [
      { required: true, message: '请选择登录角色', trigger: 'change' }
    ]
  })

  // 角色路由映射
  const roleRouteMap: Record<string, string> = {
    STUDENT: '/main/student/home',
    TEACHER: '/main/teacher/home',
    ADMIN: '/main/admin/review'
  }

  // 获取角色文本
  const getRoleText = (role: string): string => {
    const roleMap: Record<string, string> = {
      STUDENT: '同学',
      TEACHER: '老师',
      ADMIN: '管理员'
    }
    return roleMap[role] || '用户'
  }

  // 跳转到注册页面
  const goToRegister = () => {
    router.push('/register')
  }

  // 登录处理（核心修复：请求格式+响应判断）
  const handleLogin = async (): Promise<void> => {
    if (!loginFormRef.value) {
      ElMessage.error('表单初始化失败，请刷新页面重试！')
      return
    }

    // 验证表单
    try {
      await loginFormRef.value.validate()
    } catch (error) {
      console.log('表单验证失败:', error)
      return
    }

    loading.value = true

    try {
      // 修复1：改为JSON格式传参（适配后端@RequestBody）
      const requestData = {
        username: loginForm.username.trim(),
        password: loginForm.password.trim(),
        role: loginForm.role
      }

      console.log('发送登录请求，参数:', {
        ...requestData,
        password: '***' // 隐藏密码日志
      })

      // 发送登录请求（使用统一的 request 工具，走 Vite 代理）
      const userData = await loginApi(requestData as LoginRequest)

      if (userData && userData.token) {
        // 保存用户信息到本地存储
        const userInfo = {
          id: userData.id,
          username: userData.username,
          name: userData.name,
          role: userData.role,
          studentId: userData.studentId || '',
          teacherId: userData.teacherId || '',
          major: userData.major || '',
          email: userData.email || '',
          phone: userData.phone || '',
          token: userData.token
        }

        // 确保角色格式统一（转换为小写，与路由配置一致）
        const normalizedRole = (userData.role || '').toLowerCase()
        userInfo.role = normalizedRole
        
        // 保存完整的用户信息
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
        localStorage.setItem('token', userData.token || '')
        localStorage.setItem('userRole', normalizedRole)
        // 为了兼容其他页面，也单独保存这些字段
        localStorage.setItem('userId', String(userData.id || ''))
        localStorage.setItem('userName', userData.name || userData.username || '')

        console.log('用户信息已保存:', userInfo)

        // 显示登录成功消息
        ElMessage.success(`欢迎${getRoleText(loginForm.role)}，${loginForm.username}！`)

        // 根据角色跳转到对应页面
        const targetRoute = roleRouteMap[loginForm.role] || '/main/student/home'
        console.log('跳转到:', targetRoute, '角色:', loginForm.role)

        // 立即跳转（不使用setTimeout，避免延迟导致的问题）
        router.push(targetRoute).then(() => {
          console.log('路由跳转成功')
        }).catch((err) => {
          console.error('路由跳转失败:', err)
          // 如果路由跳转失败，尝试使用replace方式
          router.replace(targetRoute).catch(() => {
            // 如果还是失败，使用window.location强制跳转
            window.location.href = targetRoute
          })
        })

      } else {
        ElMessage.error('登录失败：未获取到用户信息')
      }

    } catch (error: any) {
      console.error('登录错误详情:', error)

      let errorMsg = '登录失败，请稍后重试'

      // 检查是否是网络连接错误
      if (error.code === 'ECONNABORTED' || error.message === 'Network Error' || error.message?.includes('timeout')) {
        errorMsg = '无法连接到服务器，请检查：\n1. 后端服务是否启动（端口 8080）\n2. 网络连接是否正常\n3. Vite 代理配置是否正确'
        ElMessage.error(errorMsg)
      } else if (error.response) {
        // 后端返回了错误响应（request 拦截器已经处理了，这里只做补充）
        const status = error.response.status
        const resData = error.response.data

        if (status === 400) {
          errorMsg = resData.message || '用户名或密码错误'
        } else if (status === 401) {
          errorMsg = '认证失败，请重新登录'
        } else if (status === 403) {
          errorMsg = '权限不足，无法登录'
        } else if (status === 404) {
          errorMsg = '接口不存在，请检查地址'
        } else if (status === 500) {
          errorMsg = '服务器内部错误，请联系管理员'
        } else {
          errorMsg = resData.message || `登录失败（状态码：${status}）`
        }

        console.error('后端错误响应:', resData)
        // request 拦截器已经显示了错误消息，这里不再重复显示
      } else if (error.request) {
        // 请求发送了但没有收到响应
        errorMsg = '无法连接到服务器，请检查：\n1. 后端服务是否启动（端口 8080）\n2. 网络连接是否正常\n3. Vite 代理配置是否正确'
        ElMessage.error(errorMsg)
      } else {
        // 请求配置错误或其他错误
        errorMsg = error.message || '登录失败，请稍后重试'
        ElMessage.error(errorMsg)
      }
    } finally {
      loading.value = false
    }
  }
</script>

<style scoped>
  .login-page {
    width: 100vw;
    height: 100vh;
    background: linear-gradient(135deg, #e8f4f8 0%, #f0f8fb 100%);
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
  }

  .login-card {
    width: 100%;
    max-width: 420px;
    padding: 40px;
    background: #ffffff;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  }

  .card-header {
    text-align: center;
    margin-bottom: 30px;
  }

    .card-header h2 {
      color: #1989fa;
      font-size: 24px;
      margin-bottom: 8px;
    }

    .card-header p {
      color: #666;
      font-size: 14px;
    }

  .login-form {
    margin-top: 10px;
  }

  .button-group {
    margin-top: 10px;
  }

  .register-link {
    text-align: center;
    width: 100%;
  }

    .register-link span {
      color: #666;
      margin-right: 5px;
    }

    .register-link .el-link {
      font-size: 14px;
    }

  /* 响应式适配 */
  @media (max-width: 480px) {
    .login-card {
      padding: 30px 20px;
      margin: 0 15px;
    }

    .card-header h2 {
      font-size: 20px;
    }
  }
</style>
