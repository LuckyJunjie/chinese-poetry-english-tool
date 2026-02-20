<template>
  <div class="poem-list">
    <!-- 工具栏 -->
    <el-card class="toolbar">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-input v-model="search" placeholder="搜索标题/作者" clearable @change="fetchList">
            <template #prefix>🔍</template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-select v-model="statusFilter" placeholder="状态" clearable @change="fetchList">
            <el-option label="草稿" value="draft" />
            <el-option label="待审核" value="pending_review" />
            <el-option label="已审核" value="reviewed" />
            <el-option label="已发布" value="published" />
          </el-select>
        </el-col>
        <el-col :span="14" style="text-align: right">
          <el-button type="primary" @click="$router.push('/poems/new')">
            <el-icon><Plus /></el-icon>
            新建诗歌
          </el-button>
        </el-col>
      </el-row>
    </el-card>
    
    <!-- 诗歌列表 -->
    <el-card class="poem-table">
      <el-table :data="poems" v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="titleCn" label="中文标题" min-width="150" />
        <el-table-column prop="titleEn" label="英文标题" min-width="150" />
        <el-table-column prop="author" label="作者" width="100" />
        <el-table-column prop="dynasty" label="朝代" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-rate v-model="row.difficulty" disabled :max="5" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="editPoem(row.id)">编辑</el-button>
            <el-button type="success" link @click="publishPoem(row.id)" v-if="row.status !== 'published'">发布</el-button>
            <el-button type="danger" link @click="deletePoem(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchList"
        @current-change="fetchList"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { poemApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Poem } from '@/api/types'

const router = useRouter()

const poems = ref<Poem[]>([])
const loading = ref(false)
const search = ref('')
const statusFilter = ref('')
const page = ref(1)
const size = ref(20)
const total = ref(0)
const selectedPoems = ref<Poem[]>([])

onMounted(() => {
  fetchList()
})

async function fetchList() {
  loading.value = true
  try {
    const params: any = { page: page.value, size: size.value }
    if (statusFilter.value) params.status = statusFilter.value
    poems.value = await poemApi.list(params)
    total.value = poems.value.length // 分页信息需要后端支持
  } catch (e) {
    console.error('获取列表失败', e)
  } finally {
    loading.value = false
  }
}

function editPoem(id?: number) {
  router.push(`/poems/${id}`)
}

async function publishPoem(id: number) {
  try {
    await poemApi.publish(id)
    ElMessage.success('发布成功')
    fetchList()
  } catch (e) {
    ElMessage.error('发布失败')
  }
}

async function deletePoem(id: number) {
  try {
    await ElMessageBox.confirm('确定要删除这首诗吗?', '提示', { type: 'warning' })
    await poemApi.delete(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

function handleSelectionChange(val: Poem[]) {
  selectedPoems.value = val
}

function getStatusType(status: string) {
  const map: Record<string, any> = {
    published: 'success',
    reviewed: 'warning',
    pending_review: 'info',
    draft: ''
  }
  return map[status] || ''
}

function getStatusText(status: string) {
  const map: Record<string, string> = {
    published: '已发布',
    reviewed: '已审核',
    pending_review: '待审核',
    draft: '草稿'
  }
  return map[status] || status
}
</script>

<style lang="scss" scoped>
.poem-list {
  .toolbar {
    margin-bottom: 16px;
  }
}
</style>
