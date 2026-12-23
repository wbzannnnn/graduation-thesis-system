<template>
  <div class="topic-declare-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>题目申报管理</h3>
          <el-button type="primary" @click="addTopic">
            <el-icon><Plus /></el-icon>
            新增题目
          </el-button>
        </div>
      </template>

      <!-- 已申报题目列表 -->
      <div class="topic-list-container">
        <el-table :data="topicList"
                  border
                  stripe
                  v-loading="loading"
                  style="width: 100%;">
          <el-table-column prop="id" label="题目ID" width="80"></el-table-column>
          <el-table-column prop="title" label="题目名称" min-width="200"></el-table-column>
          <el-table-column prop="major" label="所属专业" width="150"></el-table-column>
          <el-table-column prop="difficulty" label="难度等级" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.difficulty === 'EASY' ? 'success' : (scope.row.difficulty === 'MEDIUM' ? 'warning' : 'danger')">
                {{ scope.row.difficulty === 'EASY' ? '简单' : (scope.row.difficulty === 'MEDIUM' ? '中等' : '困难') }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="maxStudents" label="最大人数" width="100"></el-table-column>
          <el-table-column prop="status" label="审核状态" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'APPROVED' ? 'success' : (scope.row.status === 'PENDING' ? 'warning' : 'danger')">
                {{
                  scope.row.status === 'APPROVED' ? '已通过' :
                  (scope.row.status === 'PENDING' ? '待审核' : '已驳回')
                }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="scope">
              <el-button type="primary"
                         size="small"
                         @click="editTopic(scope.row)"
                         :disabled="scope.row.status !== 'PENDING'">
                编辑
              </el-button>
              <el-button type="danger"
                         size="small"
                         @click="deleteTopic(scope.row.id)"
                         :disabled="scope.row.status !== 'PENDING'">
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
      </div>
    </el-card>

    <!-- 新增/编辑题目弹窗 -->
    <el-dialog v-model="showAddDialog"
               title="新增题目"
               width="600px"
               :close-on-click-modal="false">
      <el-form ref="topicFormRef"
               :model="topicForm"
               :rules="topicRules"
               label-width="100px">
        <el-form-item label="题目名称" prop="title">
          <el-input v-model="topicForm.title"
                    placeholder="请输入题目名称"
                    maxlength="100"
                    show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="所属专业" prop="major">
          <el-select v-model="topicForm.major" placeholder="请选择专业">
            <el-option v-for="major in majorList"
                       :key="major"
                       :label="major"
                       :value="major"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="难度等级" prop="difficulty">
          <el-radio-group v-model="topicForm.difficulty">
            <el-radio label="EASY">简单</el-radio>
            <el-radio label="MEDIUM">中等</el-radio>
            <el-radio label="HARD">困难</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="最大人数" prop="maxStudents">
          <el-input-number v-model="topicForm.maxStudents"
                           :min="1"
                           :max="5"
                           placeholder="请输入最大人数"></el-input-number>
        </el-form-item>
        <el-form-item label="题目描述" prop="description">
          <el-input v-model="topicForm.description"
                    type="textarea"
                    placeholder="请输入题目详细描述"
                    rows="5"
                    maxlength="500"
                    show-word-limit></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary"
                   @click="submitTopic"
                   :loading="submitLoading">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const loading = ref(false)
const submitLoading = ref(false)
const showAddDialog = ref(false)
const topicFormRef = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const topicList = ref([])


// 专业列表
const majorList = ref(['计算机科学与技术', '软件工程', '物联网工程', '人工智能', '数据科学与大数据技术'])

// 题目表单（匹配后端ProjectCreateRequest）
const topicForm = reactive({
  id: '',
  title: '',
  major: '',
  difficulty: 'MEDIUM',
  maxStudents: 1,
  description: '',
  teacherId: localStorage.getItem('userId'),
  teacherName: localStorage.getItem('userName')
})

// 表单验证规则
const topicRules = ref({
  title: [
    { required: true, message: '请输入题目名称', trigger: 'blur' },
    { min: 5, max: 100, message: '题目名称长度5-100字符', trigger: 'blur' }
  ],
  major: [
    { required: true, message: '请选择所属专业', trigger: 'change' }
  ],
  difficulty: [
    { required: true, message: '请选择难度等级', trigger: 'change' }
  ],
  maxStudents: [
    { required: true, message: '请输入最大人数', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入题目描述', trigger: 'blur' },
    { min: 20, max: 500, message: '题目描述长度20-500字符', trigger: 'blur' }
  ]
})

// 初始化
onMounted(() => {
  fetchTopicList()
})

// 获取教师已申报题目（匹配后端/api/projects/teacher/{teacherId}接口）
const fetchTopicList = async () => {
  try {
    loading.value = true
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }
    const res = await axios.get(`/projects/teacher/${parseInt(userId)}`)
    // 后端返回的是数组，前端需要分页处理
    const allProjects = res.data || []
    const start = (pageNum.value - 1) * pageSize.value
    const end = start + pageSize.value
    topicList.value = allProjects.slice(start, end)
    total.value = allProjects.length
  } catch (err: any) {
    ElMessage.error('获取题目列表失败：' + (err.response?.data?.message || err.message))
  } finally {
    loading.value = false
  }
}

// 新增题目
const addTopic = () => {
  // 重置表单
  topicForm.id = ''
  topicForm.title = ''
  topicForm.major = ''
  topicForm.difficulty = 'MEDIUM'
  topicForm.maxStudents = 1
  topicForm.description = ''
  showAddDialog.value = true
}

// 编辑题目
const editTopic = (row: Omit<typeof topicForm, "id"> & { id: number }) => {
  // 填充表单
  topicForm.id = String(row.id)
  topicForm.title = row.title
  topicForm.major = row.major
  topicForm.difficulty = row.difficulty
  topicForm.maxStudents = row.maxStudents
  topicForm.description = row.description
  showAddDialog.value = true
}

// 提交题目（新增/编辑）
const submitTopic = async () => {
  if (!topicFormRef.value) return

  try {
    await topicFormRef.value.validate()
    submitLoading.value = true

    // 确保 teacherId 是整数类型
    const submitData = {
      ...topicForm,
      teacherId: parseInt(topicForm.teacherId || '0') || parseInt(localStorage.getItem('userId') || '0')
    }

    if (topicForm.id) {
      // 编辑题目（匹配后端/api/projects/{id}接口）
      await axios.put(`/projects/${topicForm.id}`, submitData)
      ElMessage.success('题目编辑成功')
    } else {
      // 新增题目（匹配后端/api/projects接口）
      await axios.post('/projects', submitData)
      ElMessage.success('题目申报成功，等待学院审核')
    }

    showAddDialog.value = false
    fetchTopicList()
  } catch (err: any) {
    ElMessage.error(err.response?.data?.message || err.message || '提交失败')
  } finally {
    submitLoading.value = false
  }
}

// 删除题目（匹配后端/api/projects/{id}接口）
const deleteTopic = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定删除该题目吗？删除后不可恢复！',
      '确认删除',
      {
        type: 'warning'
      }
    )

    await axios.delete(`/projects/${id}`)
    ElMessage.success('题目删除成功')
    fetchTopicList()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败：' + err.message)
    }
  }
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchTopicList()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  fetchTopicList()
}
</script>

<style scoped>
  .topic-declare-page {
    width: 100%;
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

  .topic-list-container {
    margin-top: 20px;
  }
</style>
