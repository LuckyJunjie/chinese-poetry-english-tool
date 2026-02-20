<template>
  <div class="book-titles">
    <el-card>
      <template #header>
        <span>生成书籍目录</span>
      </template>
      <el-form label-width="120px">
        <el-form-item label="书籍名称">
          <el-input v-model="bookName" placeholder="如：唐诗三百首" />
        </el-form-item>
        <el-form-item label="预期诗数">
          <el-input-number v-model="expectedCount" :min="10" :max="500" />
        </el-form-item>
        <el-form-item label="最大尝试次数">
          <el-input-number v-model="maxAttempts" :min="1" :max="10" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="generate" :loading="generating">
            开始生成
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 生成进度 -->
    <el-card class="progress-card" v-if="currentTask">
      <el-progress :percentage="progressPercent" :status="progressStatus" />
      <div class="task-info">
        <span>状态: {{ getStatusText(currentTask.status) }}</span>
        <span>尝试次数: {{ currentTask.attemptsMade }}/{{ currentTask.maxAttempts }}</span>
      </div>
    </el-card>
    
    <!-- 标题列表 -->
    <el-card v-if="titles.length > 0">
      <template #header>
        <span>标题列表 ({{ titles.length }})</span>
      </template>
      <div class="table-actions">
        <el-button @click="exportCsv">导出CSV</el-button>
        <el-button type="primary" @click="useForBatch">用于批量生成</el-button>
      </div>
      <el-table :data="titles" max-height="400">
        <el-table-column type="index" width="50" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="author" label="作者" />
        <el-table-column prop="dynasty" label="朝代" width="80" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { bookApi } from '@/api'
import { ElMessage } from 'element-plus'
import type { BookTitle } from '@/api/types'

const router = useRouter()

const bookName = ref('')
const expectedCount = ref(100)
const maxAttempts = ref(3)
const generating = ref(false)

const currentTask = ref<{
  taskId: number
  status: string
  attemptsMade: number
  maxAttempts: number
} | null>(null)

const titles = ref<BookTitle[]>([])

let pollTimer: number | null = null

const progressPercent = computed(() => {
  if (!currentTask.value) return 0
  if (currentTask.value.status === 'completed') return 100
  if (currentTask.value.status === 'partial') return 80
  return Math.round((currentTask.value.attemptsMade / currentTask.value.maxAttempts) * 100)
})

const progressStatus = computed(() => {
  if (currentTask.value?.status === 'completed') return 'success'
  if (currentTask.value?.status === 'failed') return 'exception'
  if (currentTask.value?.status === 'partial') return 'warning'
  return undefined
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})

async function generate() {
  if (!bookName.value.trim()) {
    return ElMessage.warning('请输入书籍名称')
  }
  
  generating.value = true
  try {
    const result = await bookApi.generateTitles(bookName.value, expectedCount.value, maxAttempts.value)
    currentTask.value = { taskId: result.taskId, status: result.status, attemptsMade: 0, maxAttempts: maxAttempts.value }
    
    // 轮询进度
    pollTimer = window.setInterval(async () => {
      try {
        const progress = await bookApi.getTaskProgress(result.taskId)
        currentTask.value = {
          taskId: progress.taskId,
          status: progress.status,
          attemptsMade: progress.attemptsMade || 0,
          maxAttempts: maxAttempts.value
        }
        if (progress.titles) {
          titles.value = progress.titles
        }
        if (progress.status === 'completed' || progress.status === 'partial' || progress.status === 'failed') {
          clearInterval(pollTimer!)
          pollTimer = null
          generating.value = false
        }
      } catch (e) {
        console.error('获取进度失败', e)
      }
    }, 2000)
    
    ElMessage.success('生成任务已启动')
  } catch (e) {
    ElMessage.error('启动失败')
    generating.value = false
  }
}

function getStatusText(status: string) {
  const map: Record<string, string> = {
    pending: '待执行',
    running: '执行中',
    completed: '已完成',
    partial: '部分一致',
    failed: '失败'
  }
  return map[status] || status
}

async function exportCsv() {
  if (!currentTask.value) return
  try {
    const csv = await bookApi.exportCsv(currentTask.value.taskId)
    const blob = new Blob([csv], { type: 'text/csv' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `${bookName.value}.csv`
    a.click()
    URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

function useForBatch() {
  // TODO: 保存到批量生成页面
  ElMessage.info('功能开发中')
}
</script>

<style lang="scss" scoped>
.book-titles {
  .progress-card {
    margin: 20px 0;
    
    .task-info {
      display: flex;
      justify-content: space-around;
      margin-top: 12px;
      color: #606266;
    }
  }
  
  .table-actions {
    margin-bottom: 16px;
    display: flex;
    gap: 12px;
  }
}
</style>
