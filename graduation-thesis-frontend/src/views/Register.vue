<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-title">
        <h1>毕业论文管理系统</h1>
        <p>请填写信息完成账号注册</p>
      </div>

      <el-form ref="registerFormRef"
               :model="registerForm"
               :rules="registerRules"
               class="register-form"
               label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username"
                    placeholder="请输入用户名（3-20位字母/数字）"
                    prefix-icon="User"
                    clearable
                    size="large"
                    trim
                    :disabled="loading"></el-input>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password"
                    type="password"
                    placeholder="请输入密码（6-16位，包含字母和数字）"
                    prefix-icon="Lock"
                    show-password
                    clearable
                    size="large"
                    :disabled="loading"></el-input>
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword"
                    type="password"
                    placeholder="请再次输入密码"
                    prefix-icon="Lock"
                    show-password
                    clearable
                    size="large"
                    :disabled="loading"></el-input>
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="registerForm.realName"
                    placeholder="请输入您的真实姓名"
                    prefix-icon="UserFilled"
                    clearable
                    size="large"
                    trim
                    :disabled="loading"></el-input>
        </el-form-item>

        <el-form-item label="用户角色" prop="role">
          <el-select v-model="registerForm.role"
                     placeholder="请选择注册角色"
                     prefix-icon="UserFilled"
                     size="large"
                     :disabled="loading"
                     clearable
                     @change="handleRoleChange">
            <el-option label="学生" value="STUDENT"></el-option>
            <el-option label="教师" value="TEACHER"></el-option>
            <el-option label="管理员" value="ADMIN"></el-option>
          </el-select>
        </el-form-item>

        <!-- 学号字段：仅学生角色显示 -->
        <el-form-item v-if="registerForm.role === 'STUDENT'" 
                     label="学号" 
                     prop="studentId">
          <el-input v-model="registerForm.studentId"
                    placeholder="请输入学号"
                    prefix-icon="User"
                    clearable
                    size="large"
                    trim
                    :disabled="loading"></el-input>
        </el-form-item>

        <el-form-item class="btn-group">
          <el-button type="primary"
                     @click="handleRegister"
                     :loading="loading"
                     size="large"
                     class="register-btn">
            完成注册
          </el-button>
          <el-button link
                     @click="$router.push('/login')"
                     size="large"
                     class="login-btn"
                     :disabled="loading">
            已有账号？立即登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, computed } from 'vue'
  import { ElMessage, ElForm } from 'element-plus'
  import { useRouter } from 'vue-router'
  import { register, type RegisterRequest } from '@/api/user'

  const router = useRouter()
  const loading = ref(false)
  const registerFormRef = ref<InstanceType<typeof ElForm>>()

  // 1. 修正：表单初始化确保无空值兜底，字段完整
  const registerForm = reactive({
    username: '',
    password: '',
    confirmPassword: '',
    realName: '',
    role: '',
    studentId: ''  // 添加学号字段
  })

  // 角色变化时重置学号
  const handleRoleChange = () => {
    if (registerForm.role !== 'STUDENT') {
      registerForm.studentId = ''
    }
  }

  // 2. 修正：强化校验规则，杜绝空值、无效值，无语法漏洞
  const registerRules = computed(() => {
    const rules: any = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' },
        { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名仅支持字母、数字和下划线', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 16, message: '密码长度为6-16个字符', trigger: 'blur' },
        { pattern: /^(?=.*[a-zA-Z])(?=.*\d)/, message: '密码必须包含字母和数字', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请再次输入密码', trigger: 'blur' },
        {
          validator: (_rule: any, value: string, callback: any) => {
            if (!value) {
              callback(new Error('确认密码不能为空'))
            } else if (value !== registerForm.password) {
              callback(new Error('两次输入的密码不一致'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ],
      realName: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' },
        { min: 2, max: 10, message: '真实姓名长度为2-10个字符', trigger: 'blur' }
      ],
      role: [
        { required: true, message: '请选择注册角色', trigger: 'change' },
        {
          validator: (_rule: any, value: string, callback: any) => {
            if (!value) {
              callback(new Error('用户角色不能为空'))
            } else if (!['STUDENT', 'TEACHER', 'ADMIN'].includes(value)) {
              callback(new Error('请选择有效的用户角色'))
            } else {
              callback()
            }
          },
          trigger: 'change'
        }
      ]
    }

    // 学生角色需要验证学号
    if (registerForm.role === 'STUDENT') {
      rules.studentId = [
        { required: true, message: '请输入学号', trigger: 'blur' },
        { min: 6, max: 20, message: '学号长度为6-20个字符', trigger: 'blur' },
        { pattern: /^[a-zA-Z0-9]+$/, message: '学号仅支持字母和数字', trigger: 'blur' }
      ]
    }

    return rules
  })

  // 3. 修正：重构handleRegister，修复参数兜底、校验逻辑，无语法错误
  const handleRegister = async () => {
    // 校验表单Ref是否存在
    if (!registerFormRef.value) {
      ElMessage.error('表单初始化失败，请刷新页面重试')
      return
    }

    try {
      // 第一步：严格触发表单校验
      await registerFormRef.value.validate()

      // 第二步：锁定加载状态，防止重复提交
      loading.value = true

      // 第三步：构造请求参数，确保字段非空、无空格，无兜底逻辑漏洞
      // 注意：后端 User 实体使用 name 字段，不是 realName
      const requestData: any = {
        username: registerForm.username.trim(),
        password: registerForm.password.trim(),
        name: registerForm.realName.trim(), // 映射为后端的 name 字段
        role: registerForm.role
      }

      // 如果是学生，添加学号
      if (registerForm.role === 'STUDENT' && registerForm.studentId) {
        requestData.studentId = registerForm.studentId.trim()
      }

      // 第四步：二次校验参数（防止trim后变为空值）
      const emptyFieldKeys: string[] = []
      for (const [key, value] of Object.entries(requestData)) {
        if (key !== 'studentId' && (!value || value === '')) {
          emptyFieldKeys.push(key)
        }
      }
      if (emptyFieldKeys.length > 0) {
        const fieldMap: Record<string, string> = {
          username: '用户名',
          password: '密码',
          realName: '真实姓名',
          role: '用户角色'
        }
        const emptyFieldNames = emptyFieldKeys.map(key => fieldMap[key] || key).join('、')
        throw new Error(`以下字段不能为空：${emptyFieldNames}`)
      }

      // 学生角色必须填写学号
      if (registerForm.role === 'STUDENT' && !requestData.studentId) {
        throw new Error('学生注册必须填写学号')
      }

      // 第五步：发送注册请求，使用统一的 request 工具（走代理）
      console.log('发送注册请求:', requestData)
      const response = await register(requestData as RegisterRequest)
      console.log('注册响应:', response)
      
      // 检查响应（后端成功时返回 User 对象，失败时返回 {success: false, message: "..."}）
      if (response && (response as any).success === false) {
        throw new Error((response as any).message || '注册失败，请稍后重试')
      }
      
      // 如果返回的是用户对象（注册成功），检查是否有 id
      if (response && (response as any).id) {
        console.log('注册成功，用户ID:', (response as any).id)
      }

      // 第六步：注册成功处理
      ElMessage.success('注册成功！请前往登录页登录')
      // 重置表单
      Object.assign(registerForm, {
        username: '',
        password: '',
        confirmPassword: '',
        realName: '',
        role: '',
        studentId: ''  // 添加学号重置
      })
      // 延迟跳转，确保用户看到提示
      setTimeout(() => {
        router.push('/login').catch(err => {
          ElMessage.warning('跳转登录页失败：' + (err as Error).message)
        })
      }, 1500)

    } catch (error: any) {
      // 优化错误提示，区分不同错误类型
      let errorMsg = '注册失败，请稍后重试'
      
      // 优先显示后端返回的错误消息
      if (error.response?.data?.message) {
        errorMsg = error.response.data.message
      } else if (error.response?.data?.msg) {
        errorMsg = error.response.data.msg
      } else if (error.message && !error.message.includes('Network Error')) {
        // 如果是网络错误，request 拦截器已经处理了，这里不重复显示
        errorMsg = error.message
      } else if (error.name === 'ValidationError') {
        errorMsg = '表单填写不完整，请检查后重试'
      }
      
      // 只在不是网络错误时显示（网络错误已在拦截器中处理）
      if (!error.code && !error.message?.includes('Network Error')) {
        ElMessage.error(errorMsg)
      }
    } finally {
      // 无论成功失败，解锁加载状态
      loading.value = false
    }
  }
</script>

<style scoped>
  .register-container {
    width: 100vw;
    height: 100vh;
    background: linear-gradient(120deg, #e6f7ff 0%, #f0f9ff 100%);
    display: flex;
    justify-content: center;
    align-items: center;
    margin: 0;
    padding: 0;
  }

  .register-card {
    width: 450px;
    padding: 40px 50px;
    background: #ffffff;
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
    box-sizing: border-box;
  }

  .register-title {
    text-align: center;
    margin-bottom: 30px;
  }

    .register-title h1 {
      color: #1677ff;
      font-size: 28px;
      margin: 0 0 8px 0;
    }

    .register-title p {
      color: #666666;
      font-size: 14px;
      margin: 0;
    }

  .register-form {
    margin-top: 10px;
  }

  .btn-group {
    margin-top: 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .register-btn {
    width: 70%;
  }

  .login-btn {
    color: #1677ff;
    font-size: 14px;
  }
</style>
