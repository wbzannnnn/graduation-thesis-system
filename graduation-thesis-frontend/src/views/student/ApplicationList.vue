<template>
  <div class="application-list-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>选题申请记录</h3>
          <el-select v-model="searchStatus"
                     placeholder="筛选状态"
                     clearable
                     @change="fetchApplicationList">
            <el-option label="全部" value=""></el-option>
            <el-option label="待确认" value="PENDING"></el-option>
            <el-option label="已确认" value="CONFIRMED"></el-option>
            <el-option label="已拒绝" value="REJECTED"></el-option>
          </el-select>
        </div>
      </template>

      <!-- 申请记录列表 -->
      <div class="application-container">
        <el-table :data="applicationList"
                  border
                  stripe
                  v-loading="loading"
                  style="width: 100%;"
                  row-key="id"
                  :expand-row-keys="expandedRows">
          <el-table-column type="expand">
            <template #default="scope">
              <el-descriptions :column="2" border style="margin-top: 10px;">
                <el-descriptions-item label="题目ID">{{ scope.row.topicId }}</el-descriptions-item>
                <el-descriptions-item label="指导教师">{{ scope.row.teacherName }}</el-descriptions-item>
                <el-descriptions-item label="申请时间">{{ scope.row.applyTime }}</el-descriptions-item>
                <el-descriptions-item label="确认时间">{{ scope.row.confirmTime || '未确认' }}</el-descriptions-item>
                <el-descriptions-item label="拒绝理由" span="2">{{ scope.row.rejectReason || '无' }}</el-descriptions-item>
              </el-descriptions>
            </template>
          </el-table-column>
          <el-table-column prop="id" label="申请ID" width="80"></el-table-column>
          <el-table-column prop="topicTitle" label="题目名称" min-width="200"></el-table-column>
          <el-table-column prop="status" label="申请状态" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : (scope.row.status === 'APPROVED' ? 'success' : (scope.row.status === 'REJECTED' ? 'danger' : 'info'))">
                {{
                  scope.row.status === 'PENDING' ? '待教师确认' :
                  (scope.row.status === 'APPROVED' ? '已通过' :
                  (scope.row.status === 'REJECTED' ? '已拒绝' : scope.row.status))
                }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="applyTime" label="申请时间" width="180"></el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button v-if="scope.row.status === 'PENDING'"
                         type="danger"
                         size="small"
                         @click="cancelApplication(scope.row.id)">
                取消申请
              </el-button>
              <span v-else>-</span>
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
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const expandedRows = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchStatus = ref('')
const applicationList = ref([])

// 初始化
onMounted(() => {
  fetchApplicationList()
})

// 获取申请记录（匹配后端/api/project-applications/student/{studentId}接口）
const fetchApplicationList = async () => {
  try {
    loading.value = true
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }
    const res = await axios.get(`/project-applications/student/${parseInt(userId)}`)
    let applications = res.data || []
    
    // 前端状态过滤
    if (searchStatus.value) {
      applications = applications.filter((app: any) => app.status === searchStatus.value)
    }
    
    // 转换数据格式
    applicationList.value = applications.map((app: any) => {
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
      
      let confirmTime = ''
      if (app.reviewedAt) {
        try {
          const date = new Date(app.reviewedAt)
          confirmTime = date.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit'
          })
        } catch (e) {
          confirmTime = app.reviewedAt
        }
      }
      
      return {
        id: app.id,
        topicId: app.projectId,
        topicTitle: app.projectTitle || '未知',
        teacherName: '未知', // 需要从项目信息中获取
        status: app.status || 'PENDING',
        applyTime: applyTime,
        confirmTime: confirmTime,
        rejectReason: app.teacherFeedback || ''
      }
    })
    
    total.value = applications.length
  } catch (err: any) {
    // 如果学生没有申请记录（404），这是正常情况，不显示错误提示
    if (err.response?.status === 404) {
      applicationList.value = []
      total.value = 0
    } else {
      ElMessage.error('获取申请记录失败：' + (err.response?.data?.message || err.message))
    }
  } finally {
    loading.value = false
  }
}

// 取消申请（匹配后端/api/project-applications/{id}/withdraw接口）
const cancelApplication = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定取消该申请吗？取消后可重新申请其他题目！',
      '确认取消',
      {
        type: 'warning'
      }
    )

    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }

    await axios.put(`/project-applications/${id}/withdraw`, null, {
      params: {
        studentId: parseInt(userId)
      }
    })
    ElMessage.success('取消申请成功')
    fetchApplicationList()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error('取消失败：' + (err.response?.data?.message || err.message))
    }
  }
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchApplicationList()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  fetchApplicationList()
}
</script>

<style scoped>
  .application-list-page {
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

  .application-container {
    margin-top: 20px;
  }
</style>
