<template>
  <div class="data-backup-page">
    <el-card shadow="hover" class="page-card">
      <template #header>
        <div class="card-header">
          <h3>数据备份与恢复</h3>
          <el-button type="primary" @click="createBackup">
            <el-icon><Download /></el-icon>
            创建备份
          </el-button>
        </div>
      </template>

      <!-- 备份列表 -->
      <div class="backup-list">
        <el-table :data="backupList"
                  border
                  stripe
                  v-loading="loading"
                  style="width: 100%; margin-top: 20px;">
          <el-table-column prop="id" label="备份ID" width="80"></el-table-column>
          <el-table-column prop="backupTime" label="备份时间" width="180"></el-table-column>
          <el-table-column prop="size" label="备份大小" width="100">
            <template #default="scope">
              {{ (scope.row.size / 1024 / 1024).toFixed(2) }} MB
            </template>
          </el-table-column>
          <el-table-column prop="status" label="备份状态" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'COMPLETED' ? 'success' : 'warning'">
                {{ scope.row.status === 'COMPLETED' ? '已完成' : '备份中' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="scope">
              <el-button type="primary"
                         size="small"
                         @click="downloadBackup(scope.row)"
                         :disabled="scope.row.status !== 'COMPLETED'">
                下载
              </el-button>
              <el-button type="danger"
                         size="small"
                         @click="deleteBackup(scope.row.id)"
                         :disabled="scope.row.status !== 'COMPLETED'">
                删除
              </el-button>
              <el-button type="default"
                         size="small"
                         @click="restoreBackup(scope.row)"
                         :disabled="scope.row.status !== 'COMPLETED'">
                恢复
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 恢复确认弹窗 -->
      <el-dialog v-model="showRestoreDialog"
                 title="确认恢复数据"
                 width="400px"
                 :close-on-click-modal="false">
        <p>确定要恢复 <strong>{{ currentBackup?.backupTime }}</strong> 的备份数据吗？</p>
        <p style="color: #dc3545; margin-top: 10px;">注意：恢复后当前数据将被覆盖，且无法撤销！</p>
        <template #footer>
          <el-button @click="showRestoreDialog = false">取消</el-button>
          <el-button type="danger"
                     @click="confirmRestore"
                     :loading="restoreLoading">
            确认恢复
          </el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download } from '@element-plus/icons-vue'

const loading = ref(false)
const restoreLoading = ref(false)
const showRestoreDialog = ref(false)
const backupList = ref<typeof mockBackups>([])
const currentBackup = ref<(typeof mockBackups)[number] | null>(null)

// 模拟备份数据
const mockBackups = Array.from({ length: 10 }, (_, i) => ({
  id: 4000 + i,
  backupTime: `2025-${String(11 + i % 2).padStart(2, '0')}-${String(10 + i).padStart(2, '0')} 15:${String(30 + i % 30).padStart(2, '0')}:00`,
  size: 5000000 + i * 1000000, // 5-14MB
  status: i === 0 ? 'BACKING_UP' : 'COMPLETED'
}))

onMounted(() => {
  fetchBackupList()
})

// 获取备份列表
const fetchBackupList = () => {
  loading.value = true
  setTimeout(() => {
    backupList.value = mockBackups
    loading.value = false
  }, 500)
}

// 创建备份
const createBackup = () => {
  // 模拟创建备份
  const newBackup = {
    id: 4000 + mockBackups.length,
    backupTime: new Date().toLocaleString(),
    size: 0,
    status: 'BACKING_UP'
  }
  backupList.value.unshift(newBackup)

  // 模拟备份完成
  setTimeout(() => {
    newBackup.size = 5000000 + mockBackups.length * 1000000
    newBackup.status = 'COMPLETED'
    ElMessage.success('备份创建成功')
  }, 2000)
}

// 下载备份
const downloadBackup = (row: (typeof mockBackups)[number]) => {
  ElMessage.success(`开始下载 ${row.backupTime} 的备份文件`)
  // 实际项目中替换为文件下载逻辑
  window.open(`http://example.com/backups/${row.id}.zip`)
}

// 删除备份
const deleteBackup = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定删除该备份吗？删除后不可恢复！',
      '确认删除',
      { type: 'warning' }
    )
    backupList.value = backupList.value.filter(item => item.id !== id)
    ElMessage.success('备份删除成功')
  } catch (err) {
    // 取消删除
  }
}

// 恢复备份
const restoreBackup = (row: (typeof mockBackups)[number]) => {
  currentBackup.value = row
  showRestoreDialog.value = true
}

// 确认恢复
const confirmRestore = () => {
  restoreLoading.value = true
  // 模拟恢复过程
  setTimeout(() => {
    ElMessage.success('数据恢复成功')
    showRestoreDialog.value = false
    restoreLoading.value = false
  }, 1500)
}
</script>

<style scoped>
  .data-backup-page {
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
