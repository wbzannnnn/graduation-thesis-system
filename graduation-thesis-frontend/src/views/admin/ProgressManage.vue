<template>
  <div class="progress-manage-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>进度管理</h3>
          <div style="display: flex; gap: 10px;">
            <el-select v-model="searchStep"
                       placeholder="筛选阶段"
                       clearable
                       @change="fetchProgressList"
                       style="width: 180px;">
              <el-option label="全部阶段" value=""></el-option>
              <el-option label="选题确认" value="0"></el-option>
              <el-option label="开题报告" value="1"></el-option>
              <el-option label="中期检查" value="2"></el-option>
              <el-option label="论文提交" value="3"></el-option>
              <el-option label="答辩评审" value="4"></el-option>
            </el-select>
            <el-button type="danger" 
                       @click="handleBatchDelete"
                       :disabled="selectedRows.length === 0">
              批量删除
            </el-button>
            <el-button type="danger" 
                       plain
                       @click="handleDeleteAll">
              清空所有
            </el-button>
          </div>
        </div>
      </template>

      <!-- 进度列表 -->
      <el-table :data="progressList"
                border
                stripe
                v-loading="loading"
                style="width: 100%; margin-top: 20px;"
                @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="studentId" label="学生学号" width="120"></el-table-column>
        <el-table-column prop="studentName" label="学生姓名" width="120"></el-table-column>
        <el-table-column prop="topicTitle" label="题目名称" min-width="200"></el-table-column>
        <el-table-column prop="step" label="当前阶段" width="100">
          <template #default="scope">
            <el-tag :type="getStepType(scope.row.step)">{{ getStepLabel(scope.row.step) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="阶段状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'APPROVED' ? 'success' : scope.row.status === 'PENDING' ? 'warning' : 'danger'">
              {{ scope.row.status === 'APPROVED' ? '已通过' : scope.row.status === 'PENDING' ? '待审核' : '未通过' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="primary"
                       size="small"
                       @click="viewProgress(scope.row)"
                       v-if="scope.row.status === 'PENDING'">
              审核
            </el-button>
            <el-button type="text"
                       size="small"
                       @click="viewProgress(scope.row)"
                       v-else>
              查看
            </el-button>
            <el-button type="danger"
                       size="small"
                       @click="handleDelete(scope.row)"
                       style="margin-left: 10px;">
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

    <!-- 进度审核弹窗 -->
    <el-dialog v-model="showReviewDialog"
               title="进度审核"
               width="600px"
               :close-on-click-modal="false">
      <el-descriptions :column="1" border v-if="currentProgress">
        <el-descriptions-item label="学生姓名">{{ currentProgress.studentName }}</el-descriptions-item>
        <el-descriptions-item label="题目名称">{{ currentProgress.topicTitle }}</el-descriptions-item>
        <el-descriptions-item label="当前阶段">{{ getStepLabel(currentProgress.step) }}</el-descriptions-item>
        <el-descriptions-item label="提交材料">{{ currentProgress.title }}</el-descriptions-item>
        <el-descriptions-item label="材料描述">{{ currentProgress.description }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentProgress.submitTime }}</el-descriptions-item>
        <el-descriptions-item label="材料附件" v-if="currentProgress.fileUrl">
          <el-link type="primary" @click="downloadFile(currentProgress.fileUrl)">{{ currentProgress.fileUrl.split('/').pop() }}</el-link>
        </el-descriptions-item>
      </el-descriptions>
      <el-form ref="reviewFormRef"
               :model="reviewForm"
               :rules="reviewRules"
               label-width="80px"
               style="margin-top: 20px;"
               v-if="currentProgress?.status === 'PENDING'">
        <el-form-item label="审核结果" prop="result">
          <el-radio-group v-model="reviewForm.result">
            <el-radio label="APPROVED">通过</el-radio>
            <el-radio label="REJECTED">不通过</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="comment" v-if="reviewForm.result === 'REJECTED'">
          <el-input v-model="reviewForm.comment"
                    type="textarea"
                    placeholder="请输入审核意见（不通过时必填）"
                    rows="4"
                    maxlength="200"
                    show-word-limit></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">关闭</el-button>
        <el-button type="primary"
                   @click="submitReview"
                   :loading="reviewLoading"
                   v-if="currentProgress?.status === 'PENDING'">
          提交审核
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const reviewLoading = ref(false)
const showReviewDialog = ref(false)
const reviewFormRef = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchStep = ref('')
interface ProgressRow {
  id: string
  studentName: string
  topicTitle: string
  step: number
  title: string
  description: string
  submitTime: string
  fileUrl: string
  status: string
}
const progressList = ref<ProgressRow[]>([])
const currentProgress = ref<ProgressRow | null>(null)
const selectedRows = ref<ProgressRow[]>([])

// 审核表单
const reviewForm = reactive({
  progressId: '',
  result: 'APPROVED',
  comment: ''
})

// 审核规则
const reviewRules = ref({
  result: [
    { required: true, message: '请选择审核结果', trigger: 'change' }
  ],
  comment: [
    { required: true, message: '请输入审核意见', trigger: 'blur' }
  ]
})

// 阶段标签
const stepLabels = ['选题确认', '开题报告', '中期检查', '论文提交', '答辩评审']
const getStepLabel = (step: number) => stepLabels[step] || '未知阶段'
const getStepType = (step: number) => ['info', 'primary', 'warning', 'success', 'danger'][step] || 'default'

// 进度数据（从localStorage或初始化为空数组）
let mockProgress: ProgressRow[] = []
// 从localStorage加载数据
const loadMockData = () => {
  const saved = localStorage.getItem('progressRecords')
  if (saved) {
    try {
      mockProgress = JSON.parse(saved)
    } catch (e) {
      mockProgress = []
    }
  } else {
    // 如果没有保存的数据，初始化为空数组
    mockProgress = []
  }
}

// 保存数据到localStorage
const saveMockData = () => {
  localStorage.setItem('progressRecords', JSON.stringify(mockProgress))
}

// 初始化时加载数据
loadMockData()

onMounted(() => {
  fetchProgressList()
})

// 获取进度列表
const fetchProgressList = () => {
  loading.value = true
  setTimeout(() => {
    // 筛选
    const filtered = mockProgress.filter(item =>
      !searchStep.value || item.step === Number(searchStep.value)
    )
    // 分页
    const start = (pageNum.value - 1) * pageSize.value
    const end = start + pageSize.value
    progressList.value = filtered.slice(start, end)
    total.value = filtered.length
    loading.value = false
  }, 500)
}

// 选择变化处理
const handleSelectionChange = (selection: ProgressRow[]) => {
  selectedRows.value = selection
}

// 单个删除
const handleDelete = async (row: ProgressRow) => {
  try {
    await ElMessageBox.confirm(
      `确定删除学生"${row.studentName}"的进度记录吗？此操作不可恢复！`,
      '确认删除',
      {
        type: 'warning',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消'
      }
    )
    
    // 从数组中删除
    const index = mockProgress.findIndex(item => item.id === row.id)
    if (index !== -1) {
      mockProgress.splice(index, 1)
      saveMockData()
      ElMessage.success('删除成功')
      fetchProgressList()
    }
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的记录')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定删除选中的 ${selectedRows.value.length} 条记录吗？此操作不可恢复！`,
      '确认批量删除',
      {
        type: 'warning',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消'
      }
    )
    
    // 获取要删除的ID列表
    const idsToDelete = selectedRows.value.map(row => row.id)
    
    // 从数组中删除
    mockProgress = mockProgress.filter(item => !idsToDelete.includes(item.id))
    saveMockData()
    
    ElMessage.success(`成功删除 ${idsToDelete.length} 条记录`)
    selectedRows.value = []
    fetchProgressList()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 清空所有
const handleDeleteAll = async () => {
  if (mockProgress.length === 0) {
    ElMessage.info('当前没有数据')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要清空所有 ${mockProgress.length} 条进度记录吗？此操作不可恢复！`,
      '确认清空所有',
      {
        type: 'warning',
        confirmButtonText: '确定清空',
        cancelButtonText: '取消',
        dangerouslyUseHTMLString: true
      }
    )
    
    mockProgress = []
    saveMockData()
    selectedRows.value = []
    ElMessage.success('已清空所有记录')
    fetchProgressList()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('清空失败')
    }
  }
}

// 查看/审核进度
const viewProgress = (row: ProgressRow) => {
  currentProgress.value = row
  reviewForm.progressId = row.id
  reviewForm.result = 'APPROVED'
  reviewForm.comment = ''
  showReviewDialog.value = true
}

// 下载文件
const downloadFile = (url: string) => {
  ElMessage.success('开始下载文件')
  // 实际项目中替换为文件下载逻辑
  window.open(url)
}

// 提交审核
const submitReview = async () => {
  if (!reviewFormRef.value) return
  try {
    await reviewFormRef.value.validate()
    reviewLoading.value = true
    // 模拟接口请求
    setTimeout(() => {
      ElMessage.success('审核成功')
      showReviewDialog.value = false
      fetchProgressList()
      reviewLoading.value = false
    }, 800)
  } catch (err) {
    ElMessage.error('请完善审核信息')
  }
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchProgressList()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  fetchProgressList()
}
</script>

<style scoped>
  .progress-manage-page {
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
