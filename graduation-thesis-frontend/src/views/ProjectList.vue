<template>
  <div class="project-list-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>题目列表</h3>
          <el-input v-model="searchKeyword"
                    placeholder="搜索题目名称/教师"
                    prefix-icon="Search"
                    @input="handleSearch"
                    clearable
                    style="width: 300px;"></el-input>
        </div>
      </template>

      <!-- 题目列表 -->
      <el-table :data="projectList"
                border
                stripe
                v-loading="loading"
                style="width: 100%; margin-top: 20px;">
        <el-table-column prop="id" label="题目ID" width="80"></el-table-column>
        <el-table-column prop="title" label="题目名称" min-width="200"></el-table-column>
        <el-table-column prop="teacherName" label="指导教师" width="120"></el-table-column>
        <el-table-column prop="major" label="所属专业" width="150"></el-table-column>
        <el-table-column prop="difficulty" label="难度等级" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.difficulty === 'EASY' ? 'success' : (scope.row.difficulty === 'MEDIUM' ? 'warning' : 'danger')">
              {{ scope.row.difficulty === 'EASY' ? '简单' : (scope.row.difficulty === 'MEDIUM' ? '中等' : '困难') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="currentStudents" label="已选人数" width="100">
          <template #default="scope">
            <span>{{ scope.row.currentStudents }}/{{ scope.row.maxStudents }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'APPROVED' ? 'success' : 'warning'">
              {{ scope.row.status === 'APPROVED' ? '可申请' : '待审核' }}
            </el-tag>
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
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const projectList = ref<typeof mockProjects>([])

// 模拟题目数据（实际项目替换为后端接口请求）
const mockProjects = Array.from({ length: 30 }, (_, i) => ({
  id: 1000 + i,
  title: `基于Vue3的${i % 5 === 0 ? '管理系统' : i % 5 === 1 ? '移动端应用' : i % 5 === 2 ? '数据分析平台' : i % 5 === 3 ? '可视化工具' : '后端接口'}设计与实现`,
  teacherName: `教师${String.fromCharCode(65 + Math.floor(i / 5))}`,
  major: ['计算机科学与技术', '软件工程', '物联网工程'][Math.floor(i / 10)],
  difficulty: ['EASY', 'MEDIUM', 'HARD'][i % 3],
  currentStudents: Math.floor(Math.random() * 3),
  maxStudents: 3,
  status: i % 4 === 0 ? 'PENDING' : 'APPROVED'
}))

onMounted(() => {
  fetchProjectList()
})

// 获取题目列表（实际项目替换为后端接口）
const fetchProjectList = () => {
  loading.value = true
  // 模拟接口延迟
  setTimeout(() => {
    // 模拟搜索过滤
    const filtered = mockProjects.filter(item =>
      item.title.includes(searchKeyword.value) ||
      item.teacherName.includes(searchKeyword.value)
    )
    // 模拟分页
    const start = (pageNum.value - 1) * pageSize.value
    const end = start + pageSize.value
    projectList.value = filtered.slice(start, end)
    total.value = filtered.length
    loading.value = false
  }, 500)
}

// 搜索处理
const handleSearch = () => {
  pageNum.value = 1
  fetchProjectList()
}

// 分页处理
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchProjectList()
}

const handleCurrentChange = (val: number) => {
  pageNum.value = val
  fetchProjectList()
}
</script>

<style scoped>
  .project-list-page {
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
