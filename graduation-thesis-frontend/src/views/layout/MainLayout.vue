<template>
  <div class="main-layout">
    <!-- 左侧侧边栏 -->
    <div class="sidebar">
      <!-- 侧边栏头部 -->
      <div class="sidebar-header">
        <h2 class="logo">毕业设计选题系统</h2>
        <el-button type="text"
                   icon="el-icon-user"
                   @click="showUserInfo = true"
                   class="user-btn">
          {{ userName }}
        </el-button>
      </div>

      <!-- 侧边栏菜单（匹配后端角色权限） -->
      <el-menu default-active="1"
               class="sidebar-menu"
               background-color="transparent"
               text-color="#fff"
               active-text-color="#ffcdd2"
               router>
        <!-- 学生菜单 -->
        <el-submenu index="1" v-if="userRole === 'student'">
          <template #title>
            <el-icon><User /></el-icon>
            <span>学生中心</span>
          </template>
          <el-menu-item index="/main/student/home">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/main/student/apply">
            <el-icon><DocumentAdd /></el-icon>
            <span>选题申请</span>
          </el-menu-item>
          <el-menu-item index="/main/student/application-list">
            <el-icon><List /></el-icon>
            <span>申请记录</span>
          </el-menu-item>
          <el-menu-item index="/main/student/progress">
            <el-icon><TrendCharts /></el-icon>
            <span>进度跟踪</span>
          </el-menu-item>
        </el-submenu>

        <!-- 教师菜单 -->
        <el-submenu index="2" v-if="userRole === 'teacher'">
          <template #title>
            <el-icon><UserFilled /></el-icon>
            <span>教师中心</span>
          </template>
          <el-menu-item index="/main/teacher/home">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/main/teacher/declare">
            <el-icon><EditPen /></el-icon>
            <span>题目申报</span>
          </el-menu-item>
          <el-menu-item index="/main/teacher/doubleselect">
            <el-icon><Connection /></el-icon>
            <span>双选管理</span>
          </el-menu-item>
        </el-submenu>

        <!-- 管理员菜单 -->
        <el-submenu index="3" v-if="userRole === 'admin'">
          <template #title>
            <el-icon><Management /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/main/admin/review">
            <el-icon><House /></el-icon>
            <span>选题审核</span>
          </el-menu-item>
          <el-menu-item index="/main/admin/progress">
            <el-icon><TrendCharts /></el-icon>
            <span>进度管理</span>
          </el-menu-item>
          <el-menu-item index="/main/admin/auth">
            <el-icon><Setting /></el-icon>
            <span>用户权限管理</span>
          </el-menu-item>
          <el-menu-item index="/main/admin/backup">
            <el-icon><Download /></el-icon>
            <span>数据备份与恢复</span>
          </el-menu-item>
        </el-submenu>
      </el-menu>
    </div>

    <!-- 右侧主内容区 -->
    <div class="main-content">
      <!-- 顶部导航 -->
      <div class="header">
        <div class="header-right">
          <el-button type="primary"
                     icon="el-icon-switch-button"
                     @click="logout">
            退出登录
          </el-button>
        </div>
      </div>

      <!-- 内容区域 -->
      <div class="content">
        <router-view />
      </div>
    </div>

    <!-- 用户信息弹窗 -->
    <el-dialog title="个人信息" v-model="showUserInfo" width="300px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="账号">{{ userId }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ userName }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="roleTagType">{{ roleName }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, computed } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import {
    User, UserFilled, House, DocumentAdd, TrendCharts,
    EditPen, Download, Management, Setting, List, Connection
  } from '@element-plus/icons-vue'
  // 移除有问题的 CheckCircle 导入

  const router = useRouter()

  // 响应式数据
  const showUserInfo = ref(false)
  const userId = ref('')
  const userName = ref('')
  const userRole = ref('')

  // 计算属性：角色名称和标签类型
  const roleName = computed(() => {
    const roleMap: Record<string, string> = {
      student: '学生',
      teacher: '教师',
      admin: '管理员'
    }
    return roleMap[userRole.value] || '未知角色'
  })

  const roleTagType = computed(() => {
    const typeMap: Record<string, string> = {
      student: 'info',
      teacher: 'primary',
      admin: 'warning'
    }
    return typeMap[userRole.value] || 'info'
  })

  // 初始化用户信息
  onMounted(() => {
    // 优先从 userInfo 中读取，如果没有则从单独存储的字段读取
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      try {
        const userInfo = JSON.parse(userInfoStr)
        userId.value = String(userInfo.id || '')
        userName.value = userInfo.name || userInfo.username || ''
        userRole.value = userInfo.role || ''
      } catch (error) {
        console.error('解析用户信息失败:', error)
        // 降级到单独存储的字段
        userId.value = localStorage.getItem('userId') || ''
        userName.value = localStorage.getItem('userName') || ''
        userRole.value = localStorage.getItem('userRole') || ''
      }
    } else {
      // 如果没有 userInfo，从单独存储的字段读取
      userId.value = localStorage.getItem('userId') || ''
      userName.value = localStorage.getItem('userName') || ''
      userRole.value = localStorage.getItem('userRole') || ''
    }
  })

  // 退出登录
  const logout = () => {
    localStorage.clear()
    ElMessage.success('退出登录成功')
    router.push('/login')
  }
</script>

<style scoped>
  /* 整体布局 */
  .main-layout {
    display: flex;
    width: 100%;
    height: 100vh;
    overflow: hidden;
  }

  /* 左侧侧边栏 */
  .sidebar {
    width: 220px;
    background: linear-gradient(180deg, #4A6B8A 0%, #5C7FA3 100%);
    color: #fff;
    height: 100%;
    box-sizing: border-box;
    box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  }

  .sidebar-header {
    padding: 20px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.2);
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .logo {
    font-size: 16px;
    font-weight: 600;
    margin: 0;
  }

  .user-btn {
    color: #fff;
  }

  .sidebar-menu {
    border-right: none;
    height: calc(100% - 70px);
    padding-top: 10px;
    background: transparent;
  }

  /* 右侧主内容区 */
  .main-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    height: 100%;
    overflow: hidden;
  }

  /* 顶部导航 */
  .header {
    height: 60px;
    background-color: #fff;
    border-bottom: 1px solid #E8F0F7;
    padding: 0 20px;
    display: flex;
    justify-content: flex-end;
    align-items: center;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  }

  .header-right {
    display: flex;
    gap: 10px;
  }

  /* 内容区域 */
  .content {
    flex: 1;
    padding: 20px;
    overflow-y: auto;
    background-color: #fafafa;
  }
</style>
