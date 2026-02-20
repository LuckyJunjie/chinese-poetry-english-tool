<template>
  <div class="settings">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="系统配置" name="system">
        <el-card>
          <el-form label-width="180px">
            <el-form-item label="LLM 提供商">
              <el-select v-model="config.llmProvider">
                <el-option label="OpenAI" value="openai" />
                <el-option label="Azure OpenAI" value="azure" />
              </el-select>
            </el-form-item>
            <el-form-item label="API Key">
              <el-input v-model="config.apiKey" type="password" show-password />
            </el-form-item>
            <el-form-item label="模型">
              <el-input v-model="config.model" />
            </el-form-item>
            <el-form-item label="每日请求上限">
              <el-input-number v-model="config.maxDailyRequests" :min="100" :max="10000" />
            </el-form-item>
            <el-form-item label="批量任务并发数">
              <el-input-number v-model="config.concurrentLimit" :min="1" :max="20" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="审核日志" name="logs">
        <el-card>
          <el-table :data="logs" v-loading="loading">
            <el-table-column prop="createdAt" label="时间" width="180" />
            <el-table-column prop="poemId" label="诗歌ID" width="100" />
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column prop="tokenUsed" label="消耗Token" width="100" />
          </el-table>
          <el-pagination
            v-model:current-page="logPage"
            :total="logTotal"
            :page-size="20"
            layout="total, prev, pager, next"
            style="margin-top: 16px; justify-content: flex-end"
          />
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="用户管理" name="users">
        <el-card>
          <template #header>
            <div class="header-row">
              <span>用户列表</span>
              <el-button type="primary" size="small" @click="showUserDialog()">新增用户</el-button>
            </div>
          </template>
          <el-table :data="users">
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="role" label="角色">
              <template #default="{ row }">
                <el-tag :type="row.role === 'admin' ? 'danger' : 'primary'">
                  {{ row.role === 'admin' ? '管理员' : '编辑' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="enabled" label="状态">
              <template #default="{ row }">
                <el-switch v-model="row.enabled" @change="toggleUser(row)" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="danger" link @click="resetPassword(row.id)">重置密码</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('system')

// 系统配置
const config = ref({
  llmProvider: 'openai',
  apiKey: '',
  model: 'gpt-4',
  maxDailyRequests: 1000,
  concurrentLimit: 5
})

// 审核日志
const logs = ref<any[]>([])
const loading = ref(false)
const logPage = ref(1)
const logTotal = ref(0)

// 用户
const users = ref<any[]>([])

onMounted(() => {
  fetchLogs()
  fetchUsers()
})

async function saveConfig() {
  // TODO: 调用API保存配置
  ElMessage.success('配置已保存')
}

async function fetchLogs() {
  loading.value = true
  // TODO: 调用API获取日志
  loading.value = false
}

async function fetchUsers() {
  // TODO: 调用API获取用户列表
}

function showUserDialog() {
  // TODO: 显示新增用户对话框
}

async function toggleUser(user: any) {
  // TODO: 调用API切换用户状态
}

async function resetPassword(userId: number) {
  // TODO: 调用API重置密码
}
</script>

<style lang="scss" scoped>
.settings {
  .header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
