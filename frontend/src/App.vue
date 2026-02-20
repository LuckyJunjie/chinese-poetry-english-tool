<template>
  <el-container class="app-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <h2>📚 诗词库</h2>
      </div>
      <el-menu
        :default-active="route.path"
        router
        class="sidebar-menu"
        background-color="#1B2A4A"
        text-color="#fff"
        active-text-color="#BF6F5A"
      >
        <el-menu-item index="/">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/poems">
          <el-icon><Document /></el-icon>
          <span>诗歌管理</span>
        </el-menu-item>
        <el-menu-item index="/poems/new">
          <el-icon><Edit /></el-icon>
          <span>新建诗歌</span>
        </el-menu-item>
        <el-menu-item index="/batch">
          <el-icon><Collection /></el-icon>
          <span>批量生成</span>
        </el-menu-item>
        <el-menu-item index="/batch-review">
          <el-icon><Checked /></el-icon>
          <span>批量审核</span>
        </el-menu-item>
        <el-menu-item index="/books">
          <el-icon><Reading /></el-icon>
          <span>书籍目录</span>
        </el-menu-item>
        <el-menu-item index="/poets">
          <el-icon><User /></el-icon>
          <span>诗人管理</span>
        </el-menu-item>
        <el-menu-item index="/tags">
          <el-icon><PriceTag /></el-icon>
          <span>标签管理</span>
        </el-menu-item>
        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <h3>{{ route.meta.title }}</h3>
        </div>
        <div class="header-right">
          <el-badge :value="pendingCount" :hidden="pendingCount === 0" class="badge">
            <el-button type="primary" @click="$router.push('/batch-review')">
              待审核
            </el-button>
          </el-badge>
          
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

const pendingCount = computed(() => appStore.pendingReviewCount)

const username = computed(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    return user.username
  }
  return 'Guest'
})

function handleCommand(command: string) {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  }
}
</script>

<style lang="scss">
.app-container {
  height: 100vh;
}

.sidebar {
  background-color: #1B2A4A;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    
    h2 {
      margin: 0;
      font-size: 18px;
    }
  }
  
  .sidebar-menu {
    border-right: none;
  }
}

.header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .header-left h3 {
    margin: 0;
    color: #1B2A4A;
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .badge {
      margin-right: 8px;
    }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 4px;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: 4px;
      
      &:hover {
        background: #f5f7fa;
      }
    }
  }
}

.main-content {
  background: #f5f7fa;
  padding: 20px;
}
</style>
