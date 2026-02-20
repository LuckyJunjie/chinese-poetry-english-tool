<template>
  <div class="batch-review">
    <el-card class="toolbar">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-select v-model="filterStatus" placeholder="状态筛选" clearable @change="fetchList">
            <el-option label="草稿" value="draft" />
            <el-option label="待审核" value="pending_review" />
            <el-option label="已审核" value="reviewed" />
          </el-select>
        </el-col>
        <el-col :span="18" style="text-align: right">
          <el-button @click="selectAll">全选</el-button>
          <el-button @click="invertSelect">反选</el-button>
          <el-button type="warning" @click="batchReview" :loading="reviewing" :disabled="selectedIds.length === 0">
            批量审核
          </el-button>
          <el-button type="success" @click="batchApprove" :disabled="selectedIds.length === 0">
            批量通过
          </el-button>
          <el-button type="danger" @click="batchDelete" :disabled="selectedIds.length === 0">
            批量删除
          </el-button>
        </el-col>
      </el-row>
    </el-card>
    
    <el-card>
      <el-table :data="poems" v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="titleCn" label="标题" />
        <el-table-column prop="author" label="作者" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核评分" width="100">
          <template #default="{ row }">
            <span v-if="row.llmReviewGrade" class="grade" :class="'grade-' + row.llmReviewGrade">
              {{ row.llmReviewGrade }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="editPoem(row.id)">编辑</el-button>
            <el-button type="warning" link @click="reviewOne(row.id)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { poemApi, batchApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Poem } from '@/api/types'

const router = useRouter()

const poems = ref<Poem[]>([])
const loading = ref(false)
const filterStatus = ref('')
const selectedIds = ref<number[]>([])
const reviewing = ref(false)

onMounted(() => {
  fetchList()
})

async function fetchList() {
  loading.value = true
  try {
    const params: any = {}
    if (filterStatus.value) params.status = filterStatus.value
    poems.value = await poemApi.list(params)
  } catch (e) {
    console.error('获取列表失败', e)
  } finally {
    loading.value = false
  }
}

function handleSelectionChange(val: Poem[]) {
  selectedIds.value = val.map(p => p.id!)
}

function selectAll() {
  selectedIds.value = poems.value.map(p => p.id!)
}

function invertSelect() {
  const allIds = poems.value.map(p => p.id!)
  selectedIds.value = allIds.filter(id => !selectedIds.value.includes(id))
}

async function batchReview() {
  if (selectedIds.value.length === 0) return
  
  reviewing.value = true
  try {
    await batchApi.review(selectedIds.value)
    ElMessage.success('批量审核任务已启动')
    fetchList()
  } catch (e) {
    ElMessage.error('审核失败')
  } finally {
    reviewing.value = false
  }
}

async function batchApprove() {
  if (selectedIds.value.length === 0) return
  
  try {
    await ElMessageBox.confirm(`确定通过选中的 ${selectedIds.value.length} 首诗歌吗?`, '提示', { type: 'warning' })
    await batchApi.approve(selectedIds.value)
    ElMessage.success('批量通过成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

async function batchDelete() {
  if (selectedIds.value.length === 0) return
  
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 首诗歌吗?`, '提示', { type: 'warning' })
    await batchApi.delete(selectedIds.value)
    ElMessage.success('批量删除成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

function editPoem(id: number) {
  router.push(`/poems/${id}`)
}

async function reviewOne(id: number) {
  try {
    await poemApi.submitReview(id)
    ElMessage.success('审核完成')
    fetchList()
  } catch (e) {
    ElMessage.error('审核失败')
  }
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
.batch-review {
  .toolbar {
    margin-bottom: 16px;
  }
  
  .grade {
    font-weight: bold;
    
    &.grade-A { color: #67c23a; }
    &.grade-B { color: #409eff; }
    &.grade-C { color: #e6a23c; }
    &.grade-D { color: #f56c6c; }
  }
}
</style>
