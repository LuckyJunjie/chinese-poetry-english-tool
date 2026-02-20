<template>
  <div class="batch-generate">
    <el-card>
      <el-steps :active="step" finish-status="success">
        <el-step title="输入标题" />
        <el-step title="配置生成" />
        <el-step title="执行生成" />
        <el-step title="批量审核" />
      </el-steps>
    </el-card>
    
    <!-- Step 1: 输入标题 -->
    <el-card class="step-card" v-show="step === 0">
      <template #header>
        <span>输入诗歌标题</span>
      </template>
      
      <el-tabs v-model="inputMethod">
        <el-tab-pane label="手动输入" name="manual">
          <el-input
            v-model="manualTitles"
            type="textarea"
            :rows="10"
            placeholder="每行一首诗，格式：诗名 或 诗名,作者"
          />
          <div class="hint">每行一个标题，可选格式：静夜思 或 静夜思,李白</div>
        </el-tab-pane>
        
        <el-tab-pane label="上传文件" name="file">
          <el-upload
            :auto-upload="false"
            :on-change="handleFileChange"
            accept=".txt,.csv"
            drag
          >
            <el-icon class="el-icon--upload"><Upload /></el-icon>
            <div class="el-upload__text">拖拽文件到此处，或点击上传</div>
            <template #tip>
              <div class="el-upload__tip">支持 TXT/CSV 文件，每行一个标题</div>
            </template>
          </el-upload>
        </el-tab-pane>
        
        <el-tab-pane label="从书籍导入" name="book">
          <el-form label-width="120px">
            <el-form-item label="选择书籍">
              <el-select v-model="selectedBookTask" placeholder="请先从书籍目录生成">
                <el-option v-for="t in bookTasks" :key="t.taskId" :label="t.bookName" :value="t.taskId" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="importFromBook">导入</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
      
      <div class="step-actions">
        <el-button type="primary" @click="nextStep" :disabled="titles.length === 0">下一步</el-button>
      </div>
    </el-card>
    
    <!-- Step 2: 配置生成 -->
    <el-card class="step-card" v-show="step === 1">
      <template #header>
        <span>生成配置</span>
      </template>
      
      <el-form label-width="140px">
        <el-form-item label="默认诗人">
          <el-select v-model="config.defaultAuthor" placeholder="无" clearable filterable allow-create>
            <el-option v-for="p in poets" :key="p.name" :label="p.name" :value="p.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="默认朝代">
          <el-select v-model="config.defaultDynasty" placeholder="无" clearable>
            <el-option label="唐" value="唐" />
            <el-option label="宋" value="宋" />
            <el-option label="元" value="元" />
          </el-select>
        </el-form-item>
        <el-form-item label="统一标签">
          <el-select v-model="config.defaultTagIds" multiple placeholder="选择标签">
            <el-option v-for="t in tags" :key="t.id" :label="t.nameCn" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否自动提交审核">
          <el-switch v-model="config.autoSubmitReview" />
        </el-form-item>
        <el-form-item label="默认是否免费">
          <el-switch v-model="config.defaultIsFree" />
        </el-form-item>
      </el-form>
      
      <div class="step-actions">
        <el-button @click="step--">上一步</el-button>
        <el-button type="primary" @click="startGenerate">开始生成</el-button>
      </div>
    </el-card>
    
    <!-- Step 3: 执行生成 -->
    <el-card class="step-card" v-show="step === 2">
      <template #header>
        <span>生成进度</span>
      </template>
      
      <div class="progress-info">
        <el-progress :percentage="progressPercent" :status="progressStatus" />
        <div class="progress-stats">
          <span>总数: {{ taskProgress.total }}</span>
          <span>已完成: {{ taskProgress.completed }}</span>
          <span>失败: {{ taskProgress.failed }}</span>
        </div>
      </div>
      
      <el-table :data="taskProgress.results || []" max-height="300">
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="author" label="作者" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'success' ? 'success' : 'danger'">
              {{ row.status === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="errorMessage" label="错误信息" />
      </el-table>
      
      <div class="step-actions">
        <el-button @click="$router.push('/batch-review')">批量审核</el-button>
        <el-button type="primary" @click="$router.push('/poems')">查看诗歌</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { batchApi, bookApi } from '@/api'
import { useAppStore } from '@/stores/app'
import { ElMessage } from 'element-plus'
import type { BatchTask } from '@/api/types'

const appStore = useAppStore()

const step = ref(0)
const inputMethod = ref('manual')
const manualTitles = ref('')
const selectedBookTask = ref<number | null>(null)
const bookTasks = ref<{ taskId: number; bookName: string }[]>([])

const titles = computed(() => {
  return manualTitles.value
    .split('\n')
    .map(t => t.trim())
    .filter(t => t)
})

const poets = computed(() => appStore.poets)
const tags = computed(() => appStore.tags)

const config = ref({
  defaultAuthor: '',
  defaultDynasty: '',
  defaultTagIds: [] as number[],
  autoSubmitReview: false,
  defaultIsFree: false
})

const taskProgress = ref<BatchTask>({
  taskId: 0,
  type: 'generate',
  status: 'pending',
  total: 0,
  completed: 0,
  failed: 0,
  results: []
})

const progressPercent = computed(() => {
  if (taskProgress.value.total === 0) return 0
  return Math.round((taskProgress.value.completed / taskProgress.value.total) * 100)
})

const progressStatus = computed(() => {
  if (taskProgress.value.status === 'completed') return 'success'
  if (taskProgress.value.status === 'failed') return 'exception'
  return undefined
})

let pollTimer: number | null = null

onMounted(async () => {
  await appStore.fetchPoets()
  await appStore.fetchTags()
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})

function handleFileChange(file: any) {
  const reader = new FileReader()
  reader.onload = (e) => {
    manualTitles.value = e.target?.result as string || ''
  }
  reader.readAsText(file.raw)
}

function importFromBook() {
  if (!selectedBookTask.value) {
    return ElMessage.warning('请选择书籍任务')
  }
  // TODO: 从书籍任务导入标题
  ElMessage.info('功能开发中')
}

function nextStep() {
  if (titles.value.length === 0) {
    return ElMessage.warning('请输入至少一个标题')
  }
  step.value = 1
}

async function startGenerate() {
  try {
    const result = await batchApi.generate({
      titles: titles.value,
      ...config.value
    })
    taskProgress.value = result
    step.value = 2
    
    // 轮询进度
    pollTimer = window.setInterval(async () => {
      try {
        const progress = await batchApi.getProgress(result.taskId)
        taskProgress.value = progress
        if (progress.status === 'completed' || progress.status === 'failed') {
          clearInterval(pollTimer!)
          pollTimer = null
        }
      } catch (e) {
        console.error('获取进度失败', e)
      }
    }, 2000)
    
    ElMessage.success('生成任务已启动')
  } catch (e) {
    ElMessage.error('启动失败')
  }
}
</script>

<style lang="scss" scoped>
.batch-generate {
  .step-card {
    margin-top: 20px;
  }
  
  .hint {
    margin-top: 8px;
    color: #909399;
    font-size: 12px;
  }
  
  .step-actions {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
    gap: 12px;
  }
  
  .progress-info {
    margin-bottom: 20px;
    
    .progress-stats {
      display: flex;
      justify-content: space-around;
      margin-top: 12px;
      color: #606266;
    }
  }
}
</style>
