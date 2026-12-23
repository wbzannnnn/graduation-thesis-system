<template>
  <div class="dashboard-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>系统概览</h3>
        </div>
      </template>

      <!-- 数据统计卡片 -->
      <div class="stats-container">
        <div class="stat-card" @mouseenter="hoverCard('student')" @mouseleave="leaveCard('student')">
          <div class="card-icon student-icon">??</div>
          <div class="card-content">
            <h3>学生总数</h3>
            <p class="stat-value">{{ stats.studentCount }}</p>
            <p class="stat-desc">已选题：{{ stats.studentSelected }} / 未选题：{{ stats.studentUnselected }}</p>
          </div>
          <div class="card-action">
            <el-button type="text" @click="$router.push('/login')">
              学生入口 →
            </el-button>
          </div>
        </div>

        <div class="stat-card" @mouseenter="hoverCard('teacher')" @mouseleave="leaveCard('teacher')">
          <div class="card-icon teacher-icon">?????</div>
          <div class="card-content">
            <h3>教师总数</h3>
            <p class="stat-value">{{ stats.teacherCount }}</p>
            <p class="stat-desc">已发布题目：{{ stats.topicPublished }} / 待审核：{{ stats.topicPending }}</p>
          </div>
          <div class="card-action">
            <el-button type="text" @click="$router.push('/login')">
              教师入口 →
            </el-button>
          </div>
        </div>

        <div class="stat-card" @mouseenter="hoverCard('topic')" @mouseleave="leaveCard('topic')">
          <div class="card-icon topic-icon">??</div>
          <div class="card-content">
            <h3>题目总数</h3>
            <p class="stat-value">{{ stats.topicCount }}</p>
            <p class="stat-desc">可申请：{{ stats.topicAvailable }} / 已选满：{{ stats.topicFull }}</p>
          </div>
          <div class="card-action">
            <el-button type="text" @click="$router.push('/login')">
              选题入口 →
            </el-button>
          </div>
        </div>
      </div>

      <!-- 角色快速入口 -->
      <div class="entry-container">
        <h3 class="entry-title">快速功能入口</h3>
        <div class="entry-cards">
          <div class="entry-card student-entry" @click="$router.push('/login')">
            <div class="entry-icon">??</div>
            <h4>学生端</h4>
            <p>选题申请 · 进度跟踪 · 材料提交</p>
          </div>
          <div class="entry-card teacher-entry" @click="$router.push('/login')">
            <div class="entry-icon">?????</div>
            <h4>教师端</h4>
            <p>题目申报 · 双选管理 · 进度审核</p>
          </div>
          <div class="entry-card admin-entry" @click="$router.push('/login')">
            <div class="entry-icon">??</div>
            <h4>管理端</h4>
            <p>选题审核 · 用户管理 · 数据备份</p>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'

// 模拟统计数据（实际项目替换为后端接口请求）
const stats = reactive({
  studentCount: 246,
  studentSelected: 189,
  studentUnselected: 57,
  teacherCount: 32,
  topicPublished: 128,
  topicPending: 15,
  topicCount: 143,
  topicAvailable: 92,
  topicFull: 51
})

// 卡片悬浮状态
const cardHover = ref({
  student: false,
  teacher: false,
  topic: false
})

const hoverCard = (type: string) => {
  cardHover.value[type as keyof typeof cardHover.value] = true
}
const leaveCard = (type: string) => {
  cardHover.value[type as keyof typeof cardHover.value] = false
}
</script>

<style scoped>
.dashboard-page {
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

.stats-container {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  margin: 20px 0;
}

.stat-card {
  flex: 1;
  min-width: 280px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.card-icon {
  font-size: 36px;
  margin-bottom: 15px;
}

.student-icon {
  color: #6aa1e0;
}

.teacher-icon {
  color: #77ca4a;
}

.topic-icon {
  color: #f5a623;
}

.card-content h3 {
  font-size: 16px;
  color: #666;
  margin: 0 0 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin: 0 0 5px;
}

.stat-desc {
  font-size: 14px;
  color: #999;
}

.card-action {
  margin-top: auto;
  text-align: right;
}

.entry-container {
  margin-top: 30px;
}

.entry-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 20px;
}

.entry-cards {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.entry-card {
  flex: 1;
  min-width: 200px;
  padding: 25px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.entry-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.student-entry {
  border-top: 3px solid #6aa1e0;
}

.teacher-entry {
  border-top: 3px solid #77ca4a;
}

.admin-entry {
  border-top: 3px solid #f5a623;
}

.entry-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.entry-card h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 5px;
}

.entry-card p {
  font-size: 12px;
  color: #999;
  line-height: 1.5;
}
</style>