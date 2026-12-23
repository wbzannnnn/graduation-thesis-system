<template>
  <div class="user-auth-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>用户权限管理</h3>
          <el-button type="primary" @click="addUser">
            <el-icon><Plus /></el-icon>
            新增用户
          </el-button>
        </div>
      </template>

      <!-- 用户列表 -->
      <el-table :data="userList"
                border
                stripe
                v-loading="loading"
                style="width: 100%; margin-top: 20px;">
        <el-table-column prop="id" label="用户ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名" width="120"></el-table-column>
        <el-table-column prop="name" label="真实姓名" width="120"></el-table-column>
        <el-table-column prop="role" label="用户角色" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'student' ? 'info' : scope.row.role === 'teacher' ? 'primary' : 'warning'">
              {{ scope.row.role === 'student' ? '学生' : scope.row.role === 'teacher' ? '教师' : '管理员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="major" label="所属专业" width="150"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary"
                       size="small"
                       @click="editUser(scope.row)"
                       :disabled="scope.row.role === 'admin' && currentUserRole !== 'admin'">
              编辑
            </el-button>
            <el-button type="danger"
                       size="small"
                       @click="deleteUser(scope.row.id)"
                       :disabled="scope.row.role === 'admin' || scope.row.id === currentUserId">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination @size-change="handleSizeChange"
                     @current-change="handleCurrentChange"
                     :current-page="pageNum"
                     :page-sizes="[10, 20, 50]"
                     :page-size="pageSize"
                     layout="total, sizes, prev, pager, next, jumper"
                     :total="total"
                     style="margin-top: 20px; text-align: right;">
      </el-pagination>
    </el-card>

    <!-- 新增/编辑用户弹窗 -->
    <el-dialog v-model="showAddDialog"
               :title="isEdit ? '编辑用户' : '新增用户'"
               width="600px"
               :close-on-click-modal="false">
      <el-form ref="userFormRef"
               :model="userForm"
               :rules="userRules"
               label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username"
                    placeholder="请输入用户名"
                    maxlength="20"
                    show-word-limit
                    :disabled="isEdit"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名" prop="name">
          <el-input v-model="userForm.name"
                    placeholder="请输入真实姓名"
                    maxlength="10"
                    show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="用户角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择用户角色">
            <el-option label="学生" value="student"></el-option>
            <el-option label="教师" value="teacher"></el-option>
            <el-option label="管理员" value="admin" :disabled="currentUserRole !== 'admin'"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="所属专业" prop="major" v-if="userForm.role !== 'admin'">
          <el-select v-model="userForm.major" placeholder="请选择所属专业">
            <el-option label="计算机科学与技术" value="计算机科学与技术"></el-option>
            <el-option label="软件工程" value="软件工程"></el-option>
            <el-option label="物联网工程" value="物联网工程"></el-option>
            <el-option label="人工智能" value="人工智能"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="userForm.password"
                    type="password"
                    placeholder="请输入密码（至少6位）"
                    maxlength="20"
                    show-word-limit></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary"
                   @click="submitUser"
                   :loading="submitLoading">
          {{ isEdit ? '保存修改' : '新增用户' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const loading = ref(false)
const submitLoading = ref(false)
const showAddDialog = ref(false)
const isEdit = ref(false)
const userFormRef = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const userList = ref<typeof mockUsers>([])
const currentUserId = ref(localStorage.getItem('userId') || '')
const currentUserRole = ref(localStorage.getItem('userRole') || '')

// 用户表单
const userForm = reactive({
  id: '',
  username: '',
  name: '',
  role: 'student',
  major: '',
  password: ''
})

// 用户规则
const userRules = ref({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度2-20字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度2-10字符', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择用户角色', trigger: 'change' }
  ],
  major: [
    { required: true, message: '请选择所属专业', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20字符', trigger: 'blur' }
  ]
})

// 模拟用户数据
const mockUsers = Array.from({ length: 30 }, (_, i) => ({
  id: 3000 + i,
  username: `user${3000 + i}`,
  name: i % 3 === 0 ? `学生${i + 1}` : i % 3 === 1 ? `教师${Math.floor(i / 3) + 1}` : `管理员${Math.floor(i / 10) + 1}`,
  role: i % 3 === 0 ? 'student' : i % 3 === 1 ? 'teacher' : 'admin',
  major: i % 3 === 0 ? ['计算机科学与技术', '软件工程', '物联网工程'][Math.floor(i / 10)] : '',
  createTime: `2025-11-${String(10 + i % 20).padStart(2, '0')} 09:${String(Math.floor(i / 2) % 60).padStart(2, '0')}:00`
}))

onMounted(() => {
  fetchUserList()
})

// 获取用户列表
const fetchUserList = () => {
  loading.value = true
  setTimeout(() => {
    // 模拟分页
    const start = (pageNum.value - 1) * pageSize.value
    const end = start + pageSize.value
    userList.value = mockUsers.slice(start, end)
    total.value = mockUsers.length
    loading.value = false
  }, 500)
}

// 新增用户
const addUser = () => {
  isEdit.value = false
  Object.assign(userForm, {
    id: '',
    username: '',
    name: '',
    role: 'student',
    major: '',
    password: ''
  })
  showAddDialog.value = true
}

// 编辑用户
const editUser = (row: (typeof mockUsers)[number]) => {
  isEdit.value = true
  Object.assign(userForm, {
    id: row.id,
    username: row.username,
    name: row.name,
    role: row.role,
    major: row.major
  })
  showAddDialog.value = true
}

// 提交用户
const submitUser = async () => {
  if (!userFormRef.value) return
  try {
    await userFormRef.value.validate()
    submitLoading.value = true
    // 模拟接口请求
    setTimeout(() => {
      ElMessage.success(isEdit.value ? '修改成功' : '新增用户成功')
      showAddDialog.value = false
      fetchUserList()
      submitLoading.value = false
    }, 800)
  } catch (err) {
    ElMessage.error('请完善表单信息')
  }
}

// 删除用户
const deleteUser = async (_id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定删除该用户吗？删除后不可恢复！',
      '确认删除',
      { type: 'warning' }
    )
    // 模拟接口请求
    setTimeout(() => {
      ElMessage.success('删除成功')
      fetchUserList()
    }, 500)
  } catch (err) {
    // 取消删除
  }
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchUserList()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  fetchUserList()
}
</script>

<style scoped>
  .user-auth-page {
    padding: 20px;
    background-color: #f5f7fa;
    min-height: 100vh;
  }

  .page-card {
    background: #fff;
    border-radius: 8px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
</style>
