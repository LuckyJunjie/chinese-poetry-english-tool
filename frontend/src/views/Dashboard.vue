<template>
  <div class="dashboard">
    <!-- 概览卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon total">📚</div>
          <div class="stat-content">
            <div class="stat-value">{{ data.totalPoems || 0 }}</div>
            <div class="stat-label">诗歌总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon published">✅</div>
          <div class="stat-content">
            <div class="stat-value">{{ data.publishedPoems || 0 }}</div>
            <div class="stat-label">已发布</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon draft">📝</div>
          <div class="stat-content">
            <div class="stat-value">{{ data.draftPoems || 0 }}</div>
            <div class="stat-label">草稿</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon pending">⏳</div>
          <div class="stat-content">
            <div class="stat-value">{{ data.pendingReviewPoems || 0 }}</div>
            <div class="stat-label">待审核</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 快捷操作和最近更新 -->
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="quick-actions">
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="action-buttons">
            <el-button type="primary" @click="$router.push('/poems/new')">
              <el-icon><Edit /></el-icon>
              新建诗歌
            </el-button>
            <el-button type="success" @click="$router.push('/batch')">
              <el-icon><Collection /></el-icon>
              批量生成
            </el-button>
            <el-button type="warning" @click="$router.push('/books')">
              <el-icon><Reading /></el-icon>
              书籍目录
            </el-button>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card class="recent-updates">
          <template #header>
            <span>最近更新</span>
          </template>
          <el-table :data="recentPoems" style="width: 100%">
            <el-table-column prop="titleCn" label="标题" />
            <el-table-column prop="author" label="作者" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="updatedAt" label="更新时间" width="180" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { dashboardApi } from '@/api'
import type { DashboardData, Poem } from '@/api/types'

const data = ref<DashboardData>({
  totalPoems: 0,
  publishedPoems: 0,
  draftPoems: 0,
  pendingReviewPoems: 0,
  recent7DaysCount: 0,
  pendingTasks: 0,
  runningBatchTasks: 0
})

const recentPoems = ref<Poem[]>([])

onMounted(async () => {
  try {
    data.value = await dashboardApi.getData()
    recentPoems.value = await dashboardApi.getRecentPoems(10)
  } catch (e) {
    console.error('获取数据失败', e)
  }
})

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
.dashboard {
  .overview-cards {
    margin-bottom: 20px;
  }
  
  .stat-card {
    display: flex;
    align-items: center;
    padding: 20px;
    
    .stat-icon {
      font-size: 36px;
      margin-right: 16px;
    }
    
    .stat-content {
      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #1B2A4A;
      }
      
      .stat-label {
        color: #909399;
        font-size: 14px;
      }
    }
  }
  
  .quick-actions {
    .action-buttons {
      display: flex;
      flex-direction: column;
      gap: 12px;
      
      .el-button {
        width: 100%;
        justify-content: flex-start;
      }
    }
  }
}
</style>
