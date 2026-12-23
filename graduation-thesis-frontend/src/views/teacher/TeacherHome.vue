<template>
  <div class="teacher-home-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>教师工作台</h3>
          <el-button type="primary" @click="$router.push('/main/teacher/declare')">
            <el-icon><EditPen /></el-icon>
            新增题目
          </el-button>
        </div>
      </template>

      <!-- 数据概览 -->
      <div class="stats-container">
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ stats.declaredCount }}</div>
              <div class="stat-label">已申报题目</div>
              <div class="stat-icon"><DocumentAdd /></div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ stats.approvedCount }}</div>
              <div class="stat-label">审核通过</div>
              <div class="stat-icon"><CircleCheck /></div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ stats.appliedCount }}</div>
              <div class="stat-label">待确认申请</div>
              <div class="stat-icon"><User /></div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-value">{{ stats.selectedCount }}</div>
              <div class="stat-label">已确认学生</div>
              <div class="stat-icon"><UserFilled /></div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 最近申请 -->
      <div class="recent-applications">
        <h4 class="section-title">最近申请（点击查看详情）</h4>
        <el-table :data="recentApplications"
                  border
                  stripe
                  v-loading="loading"
                  style="width: 100%; margin-top: 10px;"
                  @row-click="handleRowClick">
          <el-table-column prop="id" label="申请ID" width="80"></el-table-column>
          <el-table-column prop="studentName" label="学生姓名" width="120"></el-table-column>
          <el-table-column prop="topicTitle" label="题目名称" min-width="200"></el-table-column>
          <el-table-column prop="applyTime" label="申请时间" width="180"></el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : (scope.row.status === 'APPROVED' ? 'success' : (scope.row.status === 'REJECTED' ? 'danger' : 'info'))">
                {{
                  scope.row.status === 'PENDING' ? '待确认' :
                  (scope.row.status === 'APPROVED' ? '已通过' :
                  (scope.row.status === 'REJECTED' ? '已拒绝' : '已撤回'))
                }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { EditPen, DocumentAdd, CircleCheck, User, UserFilled } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const loading = ref(false)
const stats = ref({
  declaredCount: 0,
  approvedCount: 0,
  appliedCount: 0,
  selectedCount: 0
})
const recentApplications = ref([])

// 初始化数据
onMounted(() => {
  fetchTeacherStats()
  fetchRecentApplications()
})

// 获取教师数据概览（匹配后端/api/projects/teacher/stats接口）
const fetchTeacherStats = async () => {
  try {
    loading.value = true
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }
    const res = await axios.get('/projects/teacher/stats', {
      params: { teacherId: parseInt(userId) }
    })
    stats.value = res.data
  } catch (err: any) {
    ElMessage.error('获取数据概览失败：' + (err.response?.data?.message || err.message))
  } finally {
    loading.value = false
  }
}

// 获取最近申请（匹配后端/api/project-applications/teacher/recent接口）
const fetchRecentApplications = async () => {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }
    const res = await axios.get('/project-applications/teacher/recent', {
      params: {
        teacherId: parseInt(userId),
        pageNum: 1,
        pageSize: 10
      }
    })
    // 转换数据格式以匹配前端需求
    const records = res.data.records || []
    recentApplications.value = records.map((app: any) => {
      // 格式化日期时间
      let applyTime = ''
      if (app.appliedAt) {
        try {
          const date = new Date(app.appliedAt)
          applyTime = date.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit'
          })
        } catch (e) {
          applyTime = app.appliedAt
        }
      }
      return {
        id: app.id,
        studentName: app.studentName || '未知',
        topicTitle: app.projectTitle || '未知',
        applyTime: applyTime,
        status: app.status || 'PENDING'
      }
    })
  } catch (err: any) {
    ElMessage.error('获取最近申请失败：' + (err.response?.data?.message || err.message))
  }
}

// 点击行跳转到双选管理
const handleRowClick = (row: {id: number}) => {
  router.push({
    path: '/main/teacher/doubleselect',
    query: { applicationId: row.id }
  })
}
</script>

<style scoped>
  .teacher-home-page {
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

  /* 数据概览 */
  .stats-container {
    margin: 20px 0;
  }

  .stat-card {
    background: linear-gradient(135deg, #f8f9fa, #e9ecef); /* 低饱和度渐变 */
    padding: 20px;
    border-radius: 8px;
    text-align: center;
    position: relative;
    transition: all 0.3s ease;
  }

    .stat-card:hover {
      transform: translateY(-5px);
      box-shadow: 0 6px 12px rgba(0, 0, 0, 0.08);
    }

  .stat-value {
    font-size: 28px;
    font-weight: 700;
    color: #495057; /* 低饱和度文字 */
    margin-bottom: 5px;
  }

  .stat-label {
    font-size: 14px;
    color: #6c757d;
  }

  .stat-icon {
    position: absolute;
    top: 20px;
    right: 20px;
    font-size: 24px;
    color: #6aa1e0; /* 低饱和度主色 */
    opacity: 0.5;
  }

  /* 最近申请 */
  .recent-applications {
    margin-top: 30px;
  }

  .section-title {
    font-size: 16px;
    color: #495057;
    margin-bottom: 10px;
    font-weight: 600;
  }
</style>
