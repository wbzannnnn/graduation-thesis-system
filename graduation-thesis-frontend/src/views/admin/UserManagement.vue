<template>
  <div class="user-management">
    <div class="page-header">
      <h2>用户管理</h2>
      <p>管理系统用户信息</p>
    </div>

    <div class="toolbar">
      <button class="btn-primary">添加用户</button>
    </div>

    <div v-if="users.length === 0" class="empty-state">
      <p>暂无用户数据</p>
    </div>

    <div v-else class="users-table">
      <table class="table">
        <thead>
          <tr>
            <th>姓名</th>
            <th>学号/工号</th>
            <th>角色</th>
            <th>学院</th>
            <th>邮箱</th>
            <th>注册时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.name }}</td>
            <td>{{ user.id }}</td>
            <td>
              <span :class="['role-badge', user.role]">
                {{ getRoleText(user.role) }}
              </span>
            </td>
            <td>{{ user.college }}</td>
            <td>{{ user.email }}</td>
            <td>{{ user.createTime }}</td>
            <td>
              <button @click="editUser(user)" class="btn-link">编辑</button>
              <button @click="deleteUser(user)" class="btn-link danger">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <div class="pagination-info">
        共 {{ pagination.total }} 条记录
      </div>
      <div class="pagination-controls">
        <button :disabled="pagination.current === 1" class="pagination-btn">上一页</button>
        <span class="pagination-current">第 {{ pagination.current }} 页</span>
        <button class="pagination-btn">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface User {
  id: string
  name: string
  role: string
  college: string
  email: string
  createTime: string
}

const users = ref<User[]>([
  {
    id: '示例ID',
    name: '示例用户',
    role: 'student',
    college: '示例学院',
    email: 'example@email.com',
    createTime: '2024-01-01'
  }
])

const pagination = ref({
  current: 1,
  size: 10,
  total: 1
})

const getRoleText = (role: string) => {
  const textMap: { [key: string]: string } = {
    student: '学生',
    teacher: '教师',
    admin: '管理员'
  }
  return textMap[role] || role
}

const editUser = (user: User) => {
  alert(`编辑用户: ${user.name}`)
}

const deleteUser = (user: User) => {
  if (confirm(`确定要删除用户"${user.name}"吗？`)) {
    alert('用户删除成功')
  }
}
</script>

<style scoped>
  .user-management {
    padding: 20px;
  }

  .page-header {
    margin-bottom: 20px;
  }

  .toolbar {
    margin-bottom: 20px;
  }

  .btn-primary {
    padding: 10px 20px;
    background: #409EFF;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
  }

  .empty-state {
    text-align: center;
    padding: 40px;
    color: #666;
  }

  .users-table {
    background: white;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    margin-bottom: 20px;
  }

  .table {
    width: 100%;
    border-collapse: collapse;
  }

    .table th,
    .table td {
      padding: 12px 16px;
      text-align: left;
      border-bottom: 1px solid #eaeaea;
    }

    .table th {
      background: #fafafa;
      font-weight: 600;
    }

  .role-badge {
    padding: 4px 8px;
    border-radius: 4px;
    font-size: 12px;
  }

    .role-badge.student {
      background: #f0f9ff;
      color: #409EFF;
    }

    .role-badge.teacher {
      background: #fffbf0;
      color: #e6a23c;
    }

    .role-badge.admin {
      background: #fef0f0;
      color: #f56c6c;
    }

  .btn-link {
    background: none;
    border: none;
    color: #409EFF;
    cursor: pointer;
    margin-right: 10px;
  }

    .btn-link.danger {
      color: #f56c6c;
    }

  .pagination {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .pagination-controls {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .pagination-btn {
    padding: 6px 12px;
    border: 1px solid #ddd;
    background: white;
    border-radius: 4px;
    cursor: pointer;
  }

    .pagination-btn:disabled {
      color: #c0c4cc;
      cursor: not-allowed;
    }

  .pagination-current {
    padding: 0 10px;
  }
</style>
