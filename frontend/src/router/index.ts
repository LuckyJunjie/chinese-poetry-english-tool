import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: { title: '仪表盘' }
  },
  {
    path: '/poems',
    name: 'Poems',
    component: () => import('@/views/PoemList.vue'),
    meta: { title: '诗歌管理' }
  },
  {
    path: '/poems/new',
    name: 'PoemNew',
    component: () => import('@/views/PoemEdit.vue'),
    meta: { title: '新建诗歌' }
  },
  {
    path: '/poems/:id',
    name: 'PoemEdit',
    component: () => import('@/views/PoemEdit.vue'),
    meta: { title: '编辑诗歌' }
  },
  {
    path: '/batch',
    name: 'BatchGenerate',
    component: () => import('@/views/BatchGenerate.vue'),
    meta: { title: '批量生成' }
  },
  {
    path: '/batch-review',
    name: 'BatchReview',
    component: () => import('@/views/BatchReview.vue'),
    meta: { title: '批量审核' }
  },
  {
    path: '/books',
    name: 'Books',
    component: () => import('@/views/BookTitles.vue'),
    meta: { title: '书籍目录' }
  },
  {
    path: '/poets',
    name: 'Poets',
    component: () => import('@/views/PoetManage.vue'),
    meta: { title: '诗人管理' }
  },
  {
    path: '/tags',
    name: 'Tags',
    component: () => import('@/views/TagManage.vue'),
    meta: { title: '标签管理' }
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@/views/Settings.vue'),
    meta: { title: '系统设置' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = (to.meta.title as string) || '古诗词英文学习库'
  
  // 检查是否需要登录
  const isPublic = to.meta.public
  const token = localStorage.getItem('token')
  
  if (!isPublic && !token) {
    // 未登录，跳转登录页
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.name === 'Login' && token) {
    // 已登录，跳转首页
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
