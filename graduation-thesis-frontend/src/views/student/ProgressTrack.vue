<template>
  <div class="progress-track-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>毕业设计进度跟踪</h3>
        </div>
      </template>

      <!-- 进度概览（添加加载状态） -->
      <div class="progress-overview" v-if="progressInfo" v-loading="loading" element-loading-text="加载进度信息中...">
        <el-steps :active="currentStep" finish-status="success" style="margin-bottom: 30px;">
          <el-step title="选题确认" description="已完成选题申请并通过教师确认"></el-step>
          <el-step title="开题报告" description="提交开题报告并通过审核"></el-step>
          <el-step title="中期检查" description="完成中期检查并提交报告"></el-step>
          <el-step title="论文提交" description="提交毕业论文终稿"></el-step>
          <el-step title="答辩评审" description="完成答辩并通过评审"></el-step>
        </el-steps>

        <!-- 当前进度详情 -->
        <div class="current-progress">
          <h4 class="section-title">当前进度详情</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="当前阶段">{{ stepLabels[currentStep] }}</el-descriptions-item>
            <el-descriptions-item label="阶段状态">{{ progressInfo.status || '待处理' }}</el-descriptions-item>
            <el-descriptions-item label="提交时间">{{ formatTime(progressInfo.submitTime) || '未提交' }}</el-descriptions-item>
            <el-descriptions-item label="审核时间">{{ formatTime(progressInfo.reviewTime) || '未审核' }}</el-descriptions-item>
            <el-descriptions-item label="审核意见" span="2">{{ progressInfo.reviewComment || '无' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 提交表单（当前阶段未完成时显示） -->
        <div class="submit-form" v-if="!progressInfo.completed && progressInfo.status !== '待审核'">
          <h4 class="section-title">提交{{ stepLabels[currentStep] }}材料</h4>
          <el-form ref="progressFormRef"
                   :model="progressForm"
                   :rules="progressRules"
                   label-width="100px"
                   style="margin-top: 10px;">
            <el-form-item label="材料标题" prop="title">
              <el-input v-model="progressForm.title"
                        placeholder="请输入材料标题"
                        maxlength="100"
                        show-word-limit
                        clearable></el-input>
            </el-form-item>
            <el-form-item label="材料描述" prop="description">
              <el-input v-model="progressForm.description"
                        type="textarea"
                        placeholder="请输入材料详细描述"
                        rows="5"
                        maxlength="500"
                        show-word-limit
                        clearable></el-input>
            </el-form-item>
            <el-form-item label="上传文件" prop="file" :error="uploadError">
              <el-upload class="upload-demo"
                         :action="uploadUrl"
                         :headers="uploadHeaders"
                         :on-success="handleFileSuccess"
                         :before-upload="beforeFileUpload"
                         :on-error="handleFileError"
                         :on-remove="handleFileRemove"
                         v-model:file-list="fileList"
                         accept=".docx,.pdf,.zip,.rar"
                         :limit="1"
                         :disabled="submitLoading">
                <el-button type="primary" :disabled="submitLoading">点击上传</el-button>
                <div class="el-upload__tip" slot="tip">只能上传docx/pdf/zip/rar文件，且不超过10MB</div>
              </el-upload>
            </el-form-item>
            <el-form-item>
              <el-button type="primary"
                         @click="submitProgress"
                         :loading="submitLoading"
                         :disabled="submitLoading || !progressForm.fileUrl">
                提交进度
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <!-- 未选题提示 -->
      <div class="no-topic-tip" v-else v-loading="loading">
        <el-empty description="你还未完成选题，无法查看进度，请先完成选题申请"
                  :image-size="120">
          <el-button type="primary" @click="toTopicApply">
            立即选题
          </el-button>
        </el-empty>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, reactive, computed } from 'vue'
  import { ElMessage, ElForm } from 'element-plus'
  import axios from 'axios'
  import { useRouter } from 'vue-router'
  import dayjs from 'dayjs' // 推荐安装：npm install dayjs --save（日期格式化工具）

  // --------------- 类型定义（提升 TypeScript 类型安全）---------------
  /** 进度信息接口 */
  interface ProgressInfo {
    currentStep: number
    status: string
    submitTime?: string | null
    reviewTime?: string | null
    reviewComment?: string | null
    completed: boolean
    topicId: string
    [key: string]: any
  }

  /** 进度提交表单接口 */
  interface ProgressForm {
    studentId: string | null
    topicId: string
    step: number
    title: string
    description: string
    fileUrl: string
  }

  /** 步骤标签类型（约束步骤名称） */
  type StepLabel = '选题确认' | '开题报告' | '中期检查' | '论文提交' | '答辩评审'

  // --------------- 全局变量与路由实例 ---------------
  const router = useRouter()
  const loading = ref(false)
  const submitLoading = ref(false)
  const progressFormRef = ref<InstanceType<typeof ElForm>>() // 明确 Form 组件类型
  const fileList = ref<any[]>([])
  const uploadUrl = axios.getUri({ url: '/progress/upload' })
  const uploadHeaders = { Authorization: 'Bearer ' + localStorage.getItem('token') }
  const uploadError = ref('') // 文件上传错误提示
  const currentStep = ref(0)
  const progressInfo = ref<ProgressInfo | null>(null)

  // --------------- 响应式数据优化 ---------------
  // 步骤标签（用 readonly 防止被意外修改）
  const stepLabels = ref<StepLabel[]>([
    '选题确认',
    '开题报告',
    '中期检查',
    '论文提交',
    '答辩评审'
  ])

  // 进度提交表单（明确类型，初始化更规范）
  const progressForm = reactive<ProgressForm>({
    studentId: localStorage.getItem('userId'),
    topicId: '',
    step: currentStep.value,
    title: '',
    description: '',
    fileUrl: ''
  })

  // 表单验证规则（用 computed 确保响应式，避免静态值失效）
  const progressRules = computed(() => ({
    title: [
      { required: true, message: '请输入材料标题', trigger: 'blur' },
      { min: 5, max: 100, message: '标题长度5-100字符', trigger: 'blur' }
    ],
    description: [
      { required: true, message: '请输入材料描述', trigger: 'blur' },
      { min: 20, max: 500, message: '描述长度20-500字符', trigger: 'blur' }
    ]
  }))

  // --------------- 工具函数 ---------------
  /** 日期格式化（兼容 null/undefined，避免报错） */
  const formatTime = (time?: string | null) => {
    if (!time) return null
    try {
      return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
    } catch (err) {
      return '格式异常'
    }
  }

  // --------------- 业务逻辑函数 ---------------
  /** 初始化进度信息 */
  onMounted(() => {
    fetchProgressInfo()
  })

  /** 获取进度信息（优化错误处理，增加参数校验） */
  const fetchProgressInfo = async () => {
    const studentId = localStorage.getItem('userId')
    if (!studentId) {
      ElMessage.warning('请先登录再查看进度信息')
      return
    }

    try {
      loading.value = true
      
      const res = await axios.get<ProgressInfo>('/progress/student/info', {
        params: { studentId },
        timeout: 10000
      })
      progressInfo.value = res.status === 204 ? null : res.data
      currentStep.value = progressInfo.value?.currentStep ?? 0
      progressForm.step = currentStep.value
      progressForm.topicId = String(progressInfo.value?.topicId ?? '')
      progressForm.fileUrl = ''
      uploadError.value = ''
      fileList.value = []
    } catch (err: any) {
      // 更精准的错误判断（避免非 404 错误被忽略）
      const errorStatus = err.response?.status
      const errorMsg = err.response?.data?.message || err.message || '未知错误'

      if (errorStatus !== 401) {
        ElMessage.error(`获取进度信息失败：${errorMsg}`)
      }

      if (errorStatus === 401) {
        ElMessage.warning('登录状态已过期，请重新登录')
        localStorage.removeItem('userId')
        localStorage.removeItem('userName')
        router.push('/login')
      }
      
      progressInfo.value = null
    } finally {
      loading.value = false
    }
  }

  /** 文件上传前置校验（优化文件大小判断，更精准） */
  const beforeFileUpload = (file: File) => {
    uploadError.value = ''
    const fileSize = file.size / 1024 / 1024 // 转换为 MB
    const isAllowedType = ['.docx', '.pdf', '.zip', '.rar'].includes(
      file.name.slice(file.name.lastIndexOf('.')).toLowerCase()
    )

    // 先校验文件类型
    if (!isAllowedType) {
      uploadError.value = '只能上传docx、pdf、zip、rar格式的文件'
      ElMessage.error(uploadError.value)
      return false
    }

    // 再校验文件大小
    const isLt10M = fileSize <= 10
    if (!isLt10M) {
      uploadError.value = `文件大小不能超过10MB（当前${fileSize.toFixed(2)}MB）`
      ElMessage.error(uploadError.value)
      return false
    }

    return true
  }

  /** 文件上传成功处理（优化响应数据判断） */
  const handleFileSuccess = (response: any) => {
    if (response && response.fileUrl) {
      progressForm.fileUrl = response.fileUrl
      uploadError.value = ''
      ElMessage.success('文件上传成功')
    } else {
      uploadError.value = '文件上传失败，未获取到文件地址'
      ElMessage.error(uploadError.value)
    }
  }

  /** 文件上传失败处理（新增，提升容错性） */
  const handleFileError = (err: any) => {
    uploadError.value = '文件上传失败：' + (err.message || '服务器异常')
    ElMessage.error(uploadError.value)
  }

  /** 文件移除处理（新增，重置文件地址） */
  const handleFileRemove = () => {
    progressForm.fileUrl = ''
    uploadError.value = ''
    fileList.value = []
  }

  /** 提交进度（优化表单校验，增加数据兜底） */
  const submitProgress = async () => {
    if (!progressFormRef.value || submitLoading.value || !progressForm.fileUrl) return
    if (!progressForm.studentId) {
      ElMessage.warning('请先登录再提交进度')
      return
    }

    try {
      // 手动触发表单校验（确保所有规则生效）
      await progressFormRef.value.validate((valid) => {
        if (!valid) throw new Error('表单填写不完整或格式错误')
      })

      // 数据兜底（避免空值提交到后端）
      progressForm.step = currentStep.value
      progressForm.topicId = progressForm.topicId || ''

      submitLoading.value = true
      await axios.post('/progress/student/submit', progressForm, {
        timeout: 15000 // 提交请求超时时间（15秒）
      })

      ElMessage.success('进度提交成功，等待教师审核')
      // 重置表单与文件列表
      progressForm.title = ''
      progressForm.description = ''
      progressForm.fileUrl = ''
      fileList.value = []
      // 重新获取进度信息
      await fetchProgressInfo()
    } catch (err: any) {
      const errorMsg = err.response?.data?.message || err.message || '提交失败'
      ElMessage.error(errorMsg)
    } finally {
      submitLoading.value = false
    }
  }

  /** 跳转到选题页面（优化路由跳转，避免直接操作 $router） */
  const toTopicApply = () => {
    router.push('/main/student/apply').catch(err => {
      ElMessage.warning('跳转选题页面失败：' + err.message)
    })
  }
</script>

<style scoped>
  .progress-track-page {
    width: 100%;
    min-height: calc(100vh - 200px); /* 避免页面过短，提升布局美观性 */
  }

  .page-card {
    background: #fff;
    border-radius: 8px;
    padding: 0 20px 20px; /* 增加内边距，避免内容贴边 */
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 0; /* 规范内边距，与 el-card 样式统一 */
  }

  /* 进度概览 */
  .progress-overview {
    margin-bottom: 30px;
  }

  /* 章节标题 */
  .section-title {
    font-size: 16px;
    color: #495057;
    margin-bottom: 10px;
    font-weight: 600;
    border-left: 3px solid #409eff; /* 增加左侧边框，突出标题 */
    padding-left: 8px;
  }

  /* 当前进度 */
  .current-progress {
    margin-bottom: 30px;
  }

  /* 提交表单 */
  .submit-form {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px dashed #e4e7ed;
  }

  /* 未选题提示 */
  .no-topic-tip {
    padding: 40px 0;
    text-align: center;
  }

  /* 上传组件样式优化 */
  .upload-demo {
    margin-bottom: 10px;
  }
</style>
