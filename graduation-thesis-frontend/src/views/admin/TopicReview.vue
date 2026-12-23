<template>
  <div class="topic-review-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>选题审核</h3>
          <div class="search-tools">
            <el-select v-model="searchStatus"
                       placeholder="筛选审核状态"
                       clearable
                       @change="fetchTopicList"
                       style="width: 150px; margin-right: 10px;">
              <el-option label="全部" value=""></el-option>
              <el-option label="待审核" value="PENDING"></el-option>
              <el-option label="已通过" value="APPROVED"></el-option>
              <el-option label="已拒绝" value="REJECTED"></el-option>
            </el-select>
            <el-select v-model="searchMajor"
                       placeholder="筛选专业"
                       clearable
                       @change="fetchTopicList"
                       style="width: 180px; margin-right: 10px;">
              <el-option label="全部专业" value=""></el-option>
              <el-option label="计算机科学与技术" value="计算机科学与技术"></el-option>
              <el-option label="软件工程" value="软件工程"></el-option>
              <el-option label="物联网工程" value="物联网工程"></el-option>
              <el-option label="人工智能" value="人工智能"></el-option>
            </el-select>
            <el-input v-model="searchKeyword"
                      placeholder="搜索题目/教师"
                      prefix-icon="Search"
                      @input="handleSearch"
                      clearable
                      style="width: 250px;"></el-input>
          </div>
        </div>
      </template>

      <!-- 待审核题目列表 -->
      <el-table :data="topicList"
                border
                stripe
                v-loading="loading"
                style="width: 100%; margin-top: 20px;"
                row-key="id">
        <el-table-column prop="id" label="题目ID" width="80"></el-table-column>
        <el-table-column prop="title" label="题目名称" min-width="200"></el-table-column>
        <el-table-column prop="teacherName" label="申报教师" width="120"></el-table-column>
        <el-table-column prop="major" label="所属专业" width="150"></el-table-column>
        <el-table-column prop="difficulty" label="难度等级" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.difficulty === 'EASY' ? 'success' : (scope.row.difficulty === 'MEDIUM' ? 'warning' : 'danger')">
              {{ scope.row.difficulty === 'EASY' ? '简单' : (scope.row.difficulty === 'MEDIUM' ? '中等' : '困难') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maxStudents" label="可选题人数" width="100"></el-table-column>
        <el-table-column prop="status" label="审核状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : (scope.row.status === 'APPROVED' ? 'success' : 'danger')">
              {{ scope.row.status === 'PENDING' ? '待审核' : (scope.row.status === 'APPROVED' ? '已通过' : '已拒绝') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申报时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="primary"
                       size="small"
                       @click="reviewTopic(scope.row)"
                       v-if="scope.row.status === 'PENDING'">
              审核
            </el-button>
            <el-button type="text"
                       size="small"
                       @click="viewTopic(scope.row)"
                       v-else>
              查看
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

    <!-- 题目审核弹窗 -->
    <el-dialog v-model="showReviewDialog"
               title="题目审核"
               width="700px"
               :close-on-click-modal="false">
      <el-descriptions :column="1" border v-if="currentTopic">
        <el-descriptions-item label="题目名称">{{ currentTopic.title }}</el-descriptions-item>
        <el-descriptions-item label="申报教师">{{ currentTopic.teacherName }}</el-descriptions-item>
        <el-descriptions-item label="所属专业">{{ currentTopic.major }}</el-descriptions-item>
        <el-descriptions-item label="难度等级">
          {{
          currentTopic.difficulty === 'EASY' ? '简单' :
          (currentTopic.difficulty === 'MEDIUM' ? '中等' : '困难')
          }}
        </el-descriptions-item>
        <el-descriptions-item label="可选题人数">{{ currentTopic.maxStudents }}</el-descriptions-item>
        <el-descriptions-item label="题目描述">{{ currentTopic.description }}</el-descriptions-item>
        <el-descriptions-item label="申报时间">{{ currentTopic.createTime }}</el-descriptions-item>
        <el-descriptions-item 
          :label="currentTopic.status === 'APPROVED' ? '审核意见' : (currentTopic.status === 'REJECTED' ? '拒绝理由' : '')" 
          v-if="currentTopic.status !== 'PENDING' && (currentTopic.rejectReason || currentTopic.approvalComment)">
          {{ currentTopic.rejectReason || currentTopic.approvalComment }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 审核操作区（仅待审核状态显示） -->
      <el-form ref="reviewFormRef"
               :model="reviewForm"
               :rules="reviewRules"
               label-width="80px"
               style="margin-top: 20px;"
               v-if="currentTopic?.status === 'PENDING'">
        <el-form-item label="审核结果" prop="result">
          <el-radio-group v-model="reviewForm.result">
            <el-radio label="APPROVED">通过</el-radio>
            <el-radio label="REJECTED">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="comment" v-if="reviewForm.result === 'REJECTED'">
          <el-input v-model="reviewForm.comment"
                    type="textarea"
                    placeholder="请输入拒绝理由（拒绝时必填）"
                    rows="4"
                    maxlength="300"
                    show-word-limit></el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showReviewDialog = false">关闭</el-button>
        <el-button type="primary"
                   @click="submitReview"
                   :loading="reviewLoading"
                   v-if="currentTopic?.status === 'PENDING'">
          提交审核
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

// 基础状态管理
const loading = ref(false)
const reviewLoading = ref(false)
const showReviewDialog = ref(false)
const reviewFormRef = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 搜索条件
const searchStatus = ref('')
const searchMajor = ref('')
const searchKeyword = ref('')

// 数据列表
interface TopicRow {
  id: number
  title: string
  teacherName: string
  major: string
  difficulty: string
  maxStudents: number
  description: string
  createTime: string
  status: string
  rejectReason?: string
  approvalComment?: string
}
const topicList = ref<TopicRow[]>([])
const currentTopic = ref<TopicRow | null>(null)

// 审核表单
const reviewForm = reactive({
  topicId: '',
  result: 'APPROVED', // APPROVED-通过 REJECTED-拒绝
  comment: ''
})

// 审核规则
const reviewRules = ref({
  result: [
    { required: true, message: '请选择审核结果', trigger: 'change' }
  ],
  comment: [
    { 
      validator: (_rule: any, value: any, callback: any) => {
        if (reviewForm.result === 'REJECTED') {
          if (!value || !value.trim()) {
            callback(new Error('拒绝时必须填写拒绝理由'))
          } else if (value.trim().length < 10) {
            callback(new Error('拒绝理由至少10个字符'))
          } else if (value.length > 300) {
            callback(new Error('拒绝理由不能超过300个字符'))
          } else {
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

// 初始化数据
onMounted(() => {
  fetchTopicList()
})

// 获取题目列表（匹配后端/api/projects/page接口）
const fetchTopicList = async () => {
  try {
    loading.value = true
    const res = await axios.get('/projects/page', {
      params: {
        page: pageNum.value,
        size: pageSize.value,
        status: searchStatus.value || null,
        major: searchMajor.value || null
      }
    })
    
    let projects = res.data.projects || []
    
    // 前端过滤关键词（如果后端不支持关键词搜索）
    if (searchKeyword.value) {
      projects = projects.filter((item: any) =>
        item.title?.includes(searchKeyword.value) ||
        item.teacherName?.includes(searchKeyword.value)
      )
    }
    
    // 转换数据格式
    topicList.value = projects.map((p: any) => ({
      id: p.id,
      title: p.title,
      teacherName: p.teacherName || '未知',
      major: p.major || '',
      difficulty: p.difficulty || 'MEDIUM',
      maxStudents: p.maxStudents || 1,
      description: p.description || '',
      status: p.status || 'PENDING',
      createTime: p.createdAt ? new Date(p.createdAt).toLocaleString('zh-CN') : '',
      rejectReason: p.status === 'REJECTED' ? (p.approvalComment || '') : '',
      approvalComment: p.approvalComment || ''
    }))
    
    total.value = res.data.total || 0
  } catch (err: any) {
    ElMessage.error('获取题目列表失败：' + (err.response?.data?.message || err.message))
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  pageNum.value = 1 // 搜索时重置页码
  fetchTopicList()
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

// 查看题目详情
const viewTopic = (row: TopicRow) => {
  currentTopic.value = row
  showReviewDialog.value = true
}

// 审核题目
const reviewTopic = (row: TopicRow) => {
  currentTopic.value = row
  reviewForm.topicId = String(row.id)
  reviewForm.result = 'APPROVED'
  reviewForm.comment = ''
  showReviewDialog.value = true
}

// 提交审核（匹配后端/api/projects/{id}/review接口）
const submitReview = async () => {
  if (!reviewFormRef.value) return

  try {
    // 表单验证
    await reviewFormRef.value.validate()
    
    reviewLoading.value = true

    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      reviewLoading.value = false
      return
    }

    // 调用后端审核接口
    await axios.put(`/projects/${reviewForm.topicId}/review`, null, {
      params: {
        status: reviewForm.result,
        comment: reviewForm.result === 'REJECTED' ? reviewForm.comment : null,
        reviewerId: parseInt(userId)
      }
    })

    ElMessage.success(`审核${reviewForm.result === 'APPROVED' ? '通过' : '拒绝'}成功`)
    showReviewDialog.value = false
    fetchTopicList() // 刷新列表
  } catch (err: any) {
    ElMessage.error('审核失败：' + (err.response?.data?.message || err.message))
  } finally {
    reviewLoading.value = false
  }
}
</script>

<style scoped>
  /* 页面基础样式 */
  .topic-review-page {
    padding: 20px;
    background-color: #f5f7fa;
    min-height: 100vh;
    font-family: 'Microsoft Yahei', sans-serif;
  }

  .page-card {
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  }

  /* 卡片头部 */
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
  }

    .card-header h3 {
      margin: 0;
      font-size: 18px;
      color: #333;
    }

  .search-tools {
    display: flex;
    align-items: center;
  }

  /* 表格样式优化 */
  :deep(.el-table) {
    --el-table-header-text-color: #495057;
    --el-table-row-hover-bg-color: #f8f9fa;
  }

  :deep(.el-table th) {
    background-color: #fafafa;
  }

  /* 弹窗样式 */
  :deep(.el-dialog__body) {
    padding: 20px;
  }

  :deep(.el-descriptions) {
    --el-descriptions-label-color: #666;
    --el-descriptions-content-color: #333;
  }

  /* 审核表单 */
  :deep(.el-form-item) {
    margin-bottom: 15px;
  }

  /* 响应式适配 */
  @media (max-width: 768px) {
    .search-tools {
      width: 100%;
      margin-top: 10px;
    }

    .card-header {
      flex-direction: column;
      align-items: flex-start;
    }
  }
</style>
