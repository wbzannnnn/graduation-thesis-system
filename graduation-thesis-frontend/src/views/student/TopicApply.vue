<template>
  <div class="topic-apply-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>选题申请（每人限申请1个）</h3>
        </div>
      </template>

      <!-- 已申请提示 -->
      <el-alert v-if="appliedTopic"
                title="你已申请选题，不可重复申请！"
                type="info"
                closable
                style="margin: 20px 0;">
        <template #default>
          <div>已申请：《{{ appliedTopic.title }}》（指导教师：{{ appliedTopic.teacherName }}）</div>
        </template>
      </el-alert>

      <!-- 未申请时显示：筛选条件 + 选题列表（无需额外 v-else，直接嵌套即可） -->
      <div v-else>
        <!-- 筛选条件 -->
        <el-form :inline="true"
                 :model="searchForm"
                 class="search-form">
          <el-form-item label="题目名称">
            <el-input v-model="searchForm.title"
                      placeholder="请输入题目名称"
                      clearable></el-input>
          </el-form-item>
          <el-form-item label="指导教师">
            <el-input v-model="searchForm.teacherName"
                      placeholder="请输入教师姓名"
                      clearable></el-input>
          </el-form-item>
          <el-form-item label="所属专业">
            <el-select v-model="searchForm.major"
                       placeholder="请选择专业"
                       clearable>
              <el-option v-for="major in majorList"
                         :key="major"
                         :label="major"
                         :value="major"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="难度等级">
            <el-select v-model="searchForm.difficulty"
                       placeholder="请选择难度"
                       clearable>
              <el-option label="简单" value="EASY"></el-option>
              <el-option label="中等" value="MEDIUM"></el-option>
              <el-option label="困难" value="HARD"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchTopicList">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>

        <!-- 选题列表 -->
        <div class="topic-list-container">
          <el-table :data="topicList"
                    border
                    stripe
                    v-loading="loading"
                    element-loading-text="加载中..."
                    style="width: 100%; margin-top: 20px;">
            <el-table-column prop="id" label="编号" width="80"></el-table-column>
            <el-table-column prop="title" label="题目名称" min-width="300"></el-table-column>
            <el-table-column prop="teacherName" label="指导教师" width="120"></el-table-column>
            <el-table-column prop="major" label="所属专业" width="150"></el-table-column>
            <el-table-column prop="difficulty" label="难度等级" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.difficulty === 'EASY' ? 'success' : (scope.row.difficulty === 'MEDIUM' ? 'warning' : 'danger')">
                  {{ scope.row.difficulty === 'EASY' ? '简单' : (scope.row.difficulty === 'MEDIUM' ? '中等' : '困难') }}
                </el-tag>
              </template>
            </el-table-column>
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
            <el-table-column prop="maxStudents" label="最大人数" width="100"></el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="scope">
                <el-button type="primary"
                           size="small"
                           @click="applyTopic(scope.row)"
                           :disabled="scope.row.status !== 'APPROVED'">
                  申请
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
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// 响应式数据
const loading = ref(false)
const topicList = ref([])
const appliedTopic = ref<{id: number; title: string; teacherName: string; status: string} | null>(null)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

// 搜索表单（匹配后端查询参数）
const searchForm = ref({
  title: '',
  teacherName: '',
  major: '',
  difficulty: ''
})

// 专业列表（可从后端接口获取）
const majorList = ref(['计算机科学与技术', '软件工程', '物联网工程', '人工智能'])

// 初始化
onMounted(() => {
  checkAppliedTopic()
  fetchTopicList()
})

// 检查是否已申请选题（匹配后端/api/project-applications/student/{studentId}接口）
const checkAppliedTopic = async () => {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      return
    }
    const res = await axios.get(`/project-applications/student/${parseInt(userId)}`)
    if (res.data && res.data.length > 0) {
      // 获取第一个已申请的（通常学生只能申请一个）
      const application = res.data[0]
      // 需要获取对应的项目信息来显示
      if (application.projectId) {
        try {
          const projectRes = await axios.get(`/projects/${application.projectId}`)
          appliedTopic.value = {
            id: application.id,
            title: projectRes.data.title || '未知',
            teacherName: projectRes.data.teacherName || '未知',
            status: application.status
          }
        } catch (e) {
          // 如果获取项目失败，至少显示申请信息
          appliedTopic.value = {
            id: application.id,
            title: '未知题目',
            teacherName: '未知',
            status: application.status
          }
        }
      }
    }
  } catch (err: any) {
    // 如果没有申请，不显示错误（这是正常情况）
    if (err.response?.status !== 404) {
      console.error('查询已申请选题失败:', err)
    }
  }
}

// 获取选题列表（匹配后端/api/projects/page接口）
const fetchTopicList = async () => {
  try {
    loading.value = true
    // 获取较大数量的数据以便前端过滤（或获取所有数据）
    const res = await axios.get('/projects/page', {
      params: {
        page: 1,
        size: 1000, // 获取足够多的数据以便前端过滤
        status: 'APPROVED', // 只显示已审核通过的题目
        major: searchForm.value.major || null // 如果选择了专业，传给后端
      }
    })
    
    let projects = res.data.projects || []
    
    // 前端过滤其他搜索条件（因为后端只支持status和major过滤）
    if (searchForm.value.title) {
      projects = projects.filter((p: any) => 
        p.title?.includes(searchForm.value.title)
      )
    }
    if (searchForm.value.teacherName) {
      projects = projects.filter((p: any) => 
        p.teacherName?.includes(searchForm.value.teacherName)
      )
    }
    if (searchForm.value.difficulty) {
      projects = projects.filter((p: any) => 
        p.difficulty === searchForm.value.difficulty
      )
    }
    
    // 过滤已满员的题目（只显示未满的）
    projects = projects.filter((p: any) => 
      (p.currentStudents || 0) < (p.maxStudents || 1)
    )
    
    // 前端分页处理
    const start = (pageNum.value - 1) * pageSize.value
    const end = start + pageSize.value
    const paginatedProjects = projects.slice(start, end)
    
    // 转换数据格式
    topicList.value = paginatedProjects.map((p: any) => ({
      id: p.id,
      title: p.title,
      teacherName: p.teacherName || '未知',
      major: p.major || '',
      difficulty: p.difficulty || 'MEDIUM',
      status: p.status || 'APPROVED',
      maxStudents: p.maxStudents || 1,
      currentStudents: p.currentStudents || 0
    }))
    
    // total 是过滤后的总数量
    total.value = projects.length
  } catch (err: any) {
    ElMessage.error('加载选题列表失败：' + (err.response?.data?.message || err.message))
  } finally {
    loading.value = false
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    title: '',
    teacherName: '',
    major: '',
    difficulty: ''
  }
  fetchTopicList()
}

// 申请选题（匹配后端/api/project-applications接口）
const applyTopic = async (topic: {id: number; title: string}) => {
  try {
    await ElMessageBox.confirm(
      `确定申请《${topic.title}》吗？申请后不可修改或取消！`,
      '确认申请',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const userId = localStorage.getItem('userId')
    const userName = localStorage.getItem('userName')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }

    await axios.post('/project-applications', {
      projectId: topic.id,
      studentId: parseInt(userId),
      studentName: userName || '未知',
      projectTitle: topic.title,
      status: 'PENDING'
    })

    ElMessage.success('申请成功！请等待教师确认')
    checkAppliedTopic()
    fetchTopicList()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error('申请失败：' + (err.response?.data?.message || err.message || '服务器错误'))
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
  .topic-apply-page {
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

  .search-form {
    background: #f9fafc;
    padding: 15px;
    border-radius: 8px;
    margin-top: 10px;
  }

  .topic-list-container {
    margin-top: 20px;
  }
</style>
