<template>
  <div class="student-home">
    <!-- 顶部信息栏 -->
    <div class="info-header">
      <div class="welcome-info">
        <h2>欢迎回来，{{ userInfo.name || userInfo.username }}同学！</h2>
        <p class="subtitle">今天是 {{ currentDate }}，祝你学习愉快！</p>
      </div>
      <div class="user-info">
        <el-avatar :size="60" :src="userInfo.avatar" />
        <div class="user-details">
          <span class="user-name">{{ userInfo.name || userInfo.username }}</span>
          <el-tag type="info" size="small">{{ formatRole(userInfo.role) }}</el-tag>
          <span class="student-id" v-if="userInfo.studentId">学号：{{ userInfo.studentId }}</span>
        </div>
      </div>
    </div>

    <!-- 快速操作区 -->
    <div class="quick-actions">
      <h3 class="section-title">快速操作</h3>
      <div class="action-buttons">
        <div class="action-sphere float-card" @click="goToTopicApply">
          <div class="sphere-icon">
            <el-icon size="50" color="#ffffff">
              <DocumentAdd />
            </el-icon>
          </div>
          <div class="sphere-title">选题申请</div>
        </div>
        
        <div class="action-sphere float-card" @click="goToApplicationList">
          <div class="sphere-icon">
            <el-icon size="50" color="#ffffff">
              <List />
            </el-icon>
          </div>
          <div class="sphere-title">申请记录</div>
        </div>
        
        <div class="action-sphere float-card" @click="goToProgressTrack">
          <div class="sphere-icon">
            <el-icon size="50" color="#ffffff">
              <TrendCharts />
            </el-icon>
          </div>
          <div class="sphere-title">进度跟踪</div>
        </div>
        
        <div class="action-sphere float-card" @click="goToMessageCenter">
          <div class="sphere-icon">
            <el-icon size="50" color="#ffffff">
              <Message />
            </el-icon>
          </div>
          <div class="sphere-title">消息中心</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  DocumentAdd,
  List,
  TrendCharts,
  Message
} from '@element-plus/icons-vue'

// 路由实例
const router = useRouter()

// 响应式数据
const userInfo = ref({
  id: '',
  username: '',
  name: '',
  role: 'STUDENT',
  studentId: '',
  major: '',
  avatar: ''
})


// 计算属性
const currentDate = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日`
})

// 方法
const formatRole = (role: string): string => {
  const roleMap: Record<string, string> = {
    STUDENT: '学生',
    TEACHER: '教师',
    ADMIN: '管理员'
  }
  return roleMap[role] || role
}


// 页面跳转
const goToTopicApply = () => {
  router.push('/main/student/apply')
}

const goToApplicationList = () => {
  router.push('/main/student/application-list')
}

const goToProgressTrack = () => {
  router.push('/main/student/progress')
}

const goToMessageCenter = () => {
  ElMessage.info('消息中心功能开发中')
}

// 初始化
onMounted(() => {
  // 加载用户信息
  const userInfoStr = localStorage.getItem('userInfo')
  if (userInfoStr) {
    try {
      const user = JSON.parse(userInfoStr)
      userInfo.value = {
        id: user.id || '',
        username: user.username || '',
        name: user.name || user.username || '',
        role: user.role || 'STUDENT',
        studentId: user.studentId || '',
        major: user.major || '',
        avatar: user.avatar || ''
      }
    } catch (error) {
      console.error('解析用户信息失败:', error)
    }
  }

  // 可以在这里加载真实数据
})
</script>

<style scoped lang="scss">
.student-home {
  padding: 20px;
  background: linear-gradient(180deg, #fafafa 0%, #ffffff 100%);
  min-height: 100vh;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: linear-gradient(135deg, #5C7FA3 0%, #4A6B8A 100%);
  border-radius: 12px;
  color: white;
  box-shadow: 0 4px 12px rgba(92, 127, 163, 0.2);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 6px 16px rgba(92, 127, 163, 0.3);
    transform: translateY(-2px);
  }

  .welcome-info {
    h2 {
      margin: 0;
      font-size: 24px;
      color: white;
      font-weight: 600;
    }

    .subtitle {
      margin-top: 8px;
      opacity: 0.9;
    }
  }

  .user-info {
    display: flex;
    align-items: center;
    gap: 15px;

    .user-details {
      display: flex;
      flex-direction: column;
      gap: 5px;

      .user-name {
        font-size: 18px;
        font-weight: 500;
        color: white;
      }

      .student-id {
        font-size: 14px;
        opacity: 0.8;
      }
    }
  }
}

.quick-actions {
  margin-bottom: 30px;

  .section-title {
    font-size: 20px;
    margin-bottom: 30px;
    color: #333333;
    font-weight: 600;
  }

  .action-buttons {
    display: flex;
    justify-content: space-around;
    align-items: center;
    flex-wrap: wrap;
    gap: 40px;
  }

  .action-sphere {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    padding: 30px 20px;
    border-radius: 20px;
    background: linear-gradient(135deg, #ffffff 0%, #F5F8FB 100%);
    border: 1px solid #C5D5E8;
    min-width: 150px;

    &:hover {
      transform: translateY(-8px) scale(1.05);
      box-shadow: 0 8px 24px rgba(92, 127, 163, 0.2);
      border-color: #7A9BC1;
    }

    .sphere-icon {
      width: 100px;
      height: 100px;
      border-radius: 50%;
      background: linear-gradient(135deg, #5C7FA3 0%, #4A6B8A 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 15px;
      box-shadow: 0 4px 12px rgba(92, 127, 163, 0.3);
      transition: all 0.3s ease;
    }

    &:hover .sphere-icon {
      transform: scale(1.1);
      box-shadow: 0 6px 16px rgba(92, 127, 163, 0.4);
    }

    .sphere-title {
      font-size: 16px;
      font-weight: 600;
      color: #5C7FA3;
      text-align: center;
    }
  }
}
</style>
