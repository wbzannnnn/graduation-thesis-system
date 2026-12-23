// router/index.ts
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { ElMessage } from 'element-plus'

// 定义路由规则（使用 RouteRecordRaw 类型）
const routes: RouteRecordRaw[] = [
  // 基础路由（无权限）
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  // 公共页面（无权限）
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: { title: '系统概览', requiresAuth: false }
  },
  {
    path: '/project-list',
    name: 'ProjectList',
    component: () => import('@/views/ProjectList.vue'),
    meta: { title: '项目列表', requiresAuth: false }
  },
  // 测试页面（悬浮效果演示）
  {
    path: '/click-test',
    name: 'ClickTest',
    component: () => import('@/views/ClickTest.vue'),
    meta: { title: '悬浮效果演示', requiresAuth: false }
  },
  // 主布局路由（有权限）
  {
    path: '/main',
    name: 'MainLayout',
    component: () => import('@/views/layout/MainLayout.vue'),
    meta: { requiresAuth: true },
    // 动态重定向：根据用户角色跳转到对应首页
    redirect: () => {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        try {
          const userInfo = JSON.parse(userInfoStr)
          const role = (userInfo.role || '').toLowerCase()
          const roleRouteMap: Record<string, string> = {
            student: '/main/student/home',
            teacher: '/main/teacher/home',
            admin: '/main/admin/review'
          }
          return roleRouteMap[role] || '/main/student/home'
        } catch (error) {
          console.error('解析用户信息失败:', error)
        }
      }
      return '/main/student/home' // 默认重定向
    },
    children: [
      // 学生模块
      {
        path: 'student/home',
        name: 'StudentHome',
        component: () => import('@/views/student/StudentHome.vue'),
        meta: { role: 'student', title: '学生首页' }
      },
      {
        path: 'student/apply',
        name: 'TopicApply',
        component: () => import('@/views/student/TopicApply.vue'),
        meta: { role: 'student', title: '选题申请' }
      },
      {
        path: 'student/application-list',
        name: 'ApplicationList',
        component: () => import('@/views/student/ApplicationList.vue'),
        meta: { role: 'student', title: '申请记录' }
      },
      {
        path: 'student/progress',
        name: 'ProgressTrack',
        component: () => import('@/views/student/ProgressTrack.vue'),
        meta: { role: 'student', title: '进度跟踪' }
      },
      // 教师模块
      {
        path: 'teacher/home',
        name: 'TeacherHome',
        component: () => import('@/views/teacher/TeacherHome.vue'),
        meta: { role: 'teacher', title: '教师首页' }
      },
      {
        path: 'teacher/declare',
        name: 'TopicDeclare',
        component: () => import('@/views/teacher/TopicDeclare.vue'),
        meta: { role: 'teacher', title: '题目申报' }
      },
      {
        path: 'teacher/doubleselect',
        name: 'DoubleSelect',
        component: () => import('@/views/teacher/DoubleSelect.vue'),
        meta: { role: 'teacher', title: '双选管理' }
      },
      // 管理员模块
      {
        path: 'admin/review',
        name: 'TopicReview',
        component: () => import('@/views/admin/TopicReview.vue'),
        meta: { role: 'admin', title: '选题审核' }
      },
      {
        path: 'admin/progress',
        name: 'ProgressManage',
        component: () => import('@/views/admin/ProgressManage.vue'),
        meta: { role: 'admin', title: '进度管理' }
      },
      {
        path: 'admin/auth',
        name: 'UserAuth',
        component: () => import('@/views/admin/UserAuth.vue'),
        meta: { role: 'admin', title: '用户权限管理' }
      },
      {
        path: 'admin/backup',
        name: 'DataBackup',
        component: () => import('@/views/admin/DataBackup.vue'),
        meta: { role: 'admin', title: '数据备份与恢复' }
      }
    ]
  },
  // 404路由（放在所有路由最后）
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }) // 路由切换回到顶部
})

// 扩展路由 meta 类型
declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    requiresAuth?: boolean
    role?: 'student' | 'teacher' | 'admin'
  }
}

// 路由守卫（简化版：只做基本登录检查）
router.beforeEach((to, _from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 毕业设计选题系统`
  }

  // 1. 无需登录的路由直接放行
  if (to.meta.requiresAuth === false) {
    next()
    return
  }

  // 2. 检查是否已登录（简化：只检查token）
  const token = localStorage.getItem('token')
  const userInfoStr = localStorage.getItem('userInfo')
  
  if (!token || !userInfoStr) {
    // 未登录，跳转到登录页
    ElMessage.warning('请先登录')
    next('/login')
    return
  }

  // 3. 已登录，检查角色权限（简化：只做基本检查）
  try {
    const userInfo = JSON.parse(userInfoStr)
    const userRole = (userInfo.role || '').toLowerCase()
    const requiredRole = to.meta.role?.toLowerCase()
    
    // 如果路由需要特定角色，检查是否匹配
    if (requiredRole && userRole !== requiredRole) {
      // 权限不匹配，跳转到对应角色的首页
      const roleHomeMap: Record<string, string> = {
        student: '/main/student/home',
        teacher: '/main/teacher/home',
        admin: '/main/admin/review'
      }
      const fallbackRoute = roleHomeMap[userRole] || '/main/student/home'
      ElMessage.warning('无权限访问该页面，已跳转到您的首页')
      next(fallbackRoute)
      return
    }
  } catch (error) {
    console.error('解析用户信息失败:', error)
    // 用户信息损坏，清除并跳转登录
    localStorage.clear()
    ElMessage.warning('登录信息已过期，请重新登录')
    next('/login')
    return
  }

  // 4. 正常放行
  next()
})

export default router
