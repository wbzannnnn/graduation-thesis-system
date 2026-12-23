<template>
  <div class="double-select-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>选题双选管理</h3>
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

      <!-- 申请列表 -->
      <div class="application-list-container">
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
                <el-descriptions-item label="学生学号">{{ scope.row.studentId }}</el-descriptions-item>
                <el-descriptions-item label="学生姓名">{{ scope.row.studentName }}</el-descriptions-item>
                <el-descriptions-item label="所属专业">{{ scope.row.studentMajor }}</el-descriptions-item>
                <el-descriptions-item label="联系电话">{{ scope.row.studentPhone || '未填写' }}</el-descriptions-item>
                <el-descriptions-item label="申请时间">{{ scope.row.applyTime }}</el-descriptions-item>
                <el-descriptions-item label="拒绝理由">{{ scope.row.rejectReason || '无' }}</el-descriptions-item>
              </el-descriptions>
            </template>
          </el-table-column>
          <el-table-column prop="id" label="申请ID" width="80"></el-table-column>
          <el-table-column prop="topicTitle" label="题目名称" min-width="200"></el-table-column>
          <el-table-column prop="studentName" label="学生姓名" width="120"></el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : (scope.row.status === 'APPROVED' ? 'success' : (scope.row.status === 'REJECTED' ? 'danger' : 'info'))">
                {{
                  scope.row.status === 'PENDING' ? '待确认' :
                  (scope.row.status === 'APPROVED' ? '已通过' :
                  (scope.row.status === 'REJECTED' ? '已拒绝' : scope.row.status))
                }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="scope">
              <el-button type="primary"
                         size="small"
                         @click="confirmApplication(scope.row.id)"
                         :disabled="scope.row.status !== 'PENDING'">
                通过
              </el-button>
              <el-button type="danger"
                         size="small"
                         @click="showRejectDialog(scope.row.id)"
                         :disabled="scope.row.status !== 'PENDING'">
                拒绝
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

    <!-- 拒绝申请弹窗 -->
    <el-dialog v-model="showRejectDialogVisible"
               title="拒绝申请"
               width="400px"
               :close-on-click-modal="false">
      <el-form ref="rejectFormRef"
               :model="rejectForm"
               :rules="rejectRules"
               label-width="80px">
        <el-form-item label="拒绝理由" prop="reason">
          <el-input v-model="rejectForm.reason"
                    type="textarea"
                    placeholder="请输入拒绝理由（必填）"
                    rows="4"
                    maxlength="200"
                    show-word-limit></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRejectDialogVisible = false">取消</el-button>
        <el-button type="primary"
                   @click="submitReject"
                   :loading="rejectLoading">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const route = useRoute()
const loading = ref(false)
const rejectLoading = ref(false)
const showRejectDialogVisible = ref(false)
const rejectFormRef = ref()
const expandedRows = ref<number[]>([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchStatus = ref('')
const applicationList = ref([])

// 拒绝表单（匹配后端ProjectApplicationRejectRequest）
const rejectForm = reactive({
  applicationId: '',
  reason: ''
})

// 拒绝表单验证规则
const rejectRules = ref({
  reason: [
    { required: true, message: '请输入拒绝理由', trigger: 'blur' },
    { min: 10, max: 200, message: '拒绝理由长度10-200字符', trigger: 'blur' }
  ]
})

// 初始化
onMounted(() => {
  fetchApplicationList()
  // 如果从首页跳转带了applicationId，自动展开该行
  if (typeof route.query.applicationId === 'string' && /^\d+$/.test(route.query.applicationId)) {
    expandedRows.value = [Number(route.query.applicationId)]
  }
})

// 获取申请列表（匹配后端/api/project-applications/teacher/recent接口）
const fetchApplicationList = async () => {
  try {
    loading.value = true
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }
    const res = await axios.get('/project-applications/teacher/recent', {
      params: {
        teacherId: parseInt(userId),
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    // 过滤状态（前端过滤，因为后端接口返回所有申请）
    let records = res.data.records || []
    if (searchStatus.value) {
      records = records.filter((app: any) => app.status === searchStatus.value)
    }
    applicationList.value = records.map((app: any) => ({
      id: app.id,
      studentId: app.studentId,
      studentName: app.studentName || '未知',
      topicTitle: app.projectTitle || '未知',
      status: app.status || 'PENDING',
      applyTime: app.appliedAt ? new Date(app.appliedAt).toLocaleString('zh-CN') : '',
      studentMajor: '', // 这些字段需要从其他接口获取或后端返回
      studentPhone: '',
      rejectReason: app.teacherFeedback || ''
    }))
    total.value = records.length
  } catch (err: any) {
    ElMessage.error('获取申请列表失败：' + (err.response?.data?.message || err.message))
  } finally {
    loading.value = false
  }
}

// 显示拒绝弹窗
const showRejectDialog = (id: number) => {
  rejectForm.applicationId = String(id)
  rejectForm.reason = ''
  showRejectDialogVisible.value = true
}

// 确认申请（匹配后端/api/project-applications/{id}/review接口）
const confirmApplication = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定确认该学生的申请吗？确认后学生将无法修改选题！',
      '确认申请',
      {
        type: 'warning'
      }
    )

    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }

    await axios.put(`/project-applications/${id}/review`, null, {
      params: {
        status: 'APPROVED',
        teacherId: parseInt(userId)
      }
    })
    ElMessage.success('确认成功')
    fetchApplicationList()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error('确认失败：' + (err.response?.data?.message || err.message))
    }
  }
}

// 提交拒绝申请（匹配后端/api/project-applications/{id}/review接口）
const submitReject = async () => {
  if (!rejectFormRef.value) return

  try {
    await rejectFormRef.value.validate()
    rejectLoading.value = true

    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户ID')
      return
    }

    await axios.put(`/project-applications/${rejectForm.applicationId}/review`, null, {
      params: {
        status: 'REJECTED',
        feedback: rejectForm.reason,
        teacherId: parseInt(userId)
      }
    })

    ElMessage.success('拒绝成功')
    showRejectDialogVisible.value = false
    fetchApplicationList()
  } catch (err: any) {
    ElMessage.error(err.response?.data?.message || err.message || '拒绝失败')
  } finally {
    rejectLoading.value = false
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
  .double-select-page {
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

  .application-list-container {
    margin-top: 20px;
  }
</style>
