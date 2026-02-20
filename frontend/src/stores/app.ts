import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { DashboardData, Poem, Tag, Poet } from '@/api/types'

export const useAppStore = defineStore('app', () => {
  // 状态
  const dashboardData = ref<DashboardData | null>(null)
  const pendingReviewCount = ref(0)
  const runningBatchTasks = ref(0)
  const poets = ref<Poet[]>([])
  const tags = ref<Tag[]>([])
  const loading = ref(false)
  
  // 用户信息
  const user = computed(() => {
    const userStr = localStorage.getItem('user')
    return userStr ? JSON.parse(userStr) : null
  })
  
  const isLoggedIn = computed(() => !!localStorage.getItem('token'))
  
  // Actions
  async function fetchDashboard() {
    loading.value = true
    try {
      const res = await fetch('/api/dashboard')
      dashboardData.value = await res.json()
      pendingReviewCount.value = dashboardData.value?.pendingReviewPoems || 0
    } catch (e) {
      console.error('获取仪表盘数据失败', e)
    } finally {
      loading.value = false
    }
  }
  
  async function fetchPoets() {
    try {
      const res = await fetch('/api/poets')
      poets.value = await res.json()
    } catch (e) {
      console.error('获取诗人列表失败', e)
    }
  }
  
  async function fetchTags() {
    try {
      const res = await fetch('/api/tags')
      tags.value = await res.json()
    } catch (e) {
      console.error('获取标签列表失败', e)
    }
  }
  
  function logout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
  
  return {
    dashboardData,
    pendingReviewCount,
    runningBatchTasks,
    poets,
    tags,
    loading,
    user,
    isLoggedIn,
    fetchDashboard,
    fetchPoets,
    fetchTags,
    logout
  }
})
