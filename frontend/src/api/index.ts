import type { 
  DashboardData, 
  Poem, 
  Poet, 
  Tag, 
  LlmReviewResponse,
  BatchTask,
  BookTitle 
} from './types'

const BASE_URL = '/api'

// 通用请求函数
async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE_URL}${url}`, {
    headers: {
      'Content-Type': 'application/json',
      ...options?.headers
    },
    ...options
  })
  
  if (!res.ok) {
    // 解析错误响应
    try {
      const error = await res.json()
      throw new Error(error.message || `请求失败: ${res.status}`)
    } catch (e) {
      if (e instanceof Error) throw e
      throw new Error(`请求失败: ${res.status}`)
    }
  }
  
  // 处理空响应
  const text = await res.text()
  if (!text) return null as T
  
  return JSON.parse(text) as T
}

// 错误处理工具
export function handleApiError(error: unknown): string {
  if (error instanceof Error) {
    return error.message
  }
  return '未知错误'
}

// ==================== 仪表盘API ====================
export const dashboardApi = {
  getData: () => request<DashboardData>('/dashboard'),
  getRecentPoems: (limit = 10) => request<Poem[]>(`/dashboard/recent?limit=${limit}`)
}

// ==================== 诗歌API ====================
export const poemApi = {
  list: (params?: { status?: string; page?: number; size?: number }) => {
    const query = new URLSearchParams(params as any).toString()
    return request<{ records: Poem[]; total: number }>(`/poems${query ? '?' + query : ''}`)
  },
  
  get: (id: number) => request<Poem>(`/poems/${id}`),
  
  create: (data: Partial<Poem>) => 
    request<Poem>('/poems', { method: 'POST', body: JSON.stringify(data) }),
  
  update: (id: number, data: Partial<Poem>) => 
    request<Poem>(`/poems/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  
  delete: (id: number) => 
    request<void>(`/poems/${id}`, { method: 'DELETE' }),
  
  submitReview: (id: number) => 
    request<LlmReviewResponse>(`/poems/${id}/review`, { method: 'POST' }),
  
  optimize: (id: number, field: string) => 
    request<Poem>(`/poems/${id}/optimize?field=${field}`, { method: 'POST' }),
  
  publish: (id: number) => 
    request<void>(`/poems/${id}/publish`, { method: 'POST' }),
  
  generatePinyin: (content: string) => 
    request<string>('/poems/generate-pinyin', { 
      method: 'POST', 
      body: JSON.stringify({ content }) 
    }),
  
  generateTranslation: (content: string, style?: string) => 
    request<string>('/poems/generate-translation', { 
      method: 'POST', 
      body: JSON.stringify({ content, style }) 
    }),
  
  generateTip: (content: string, style?: string) => 
    request<string>('/poems/generate-tip', { 
      method: 'POST', 
      body: JSON.stringify({ content, style }) 
    }),
  
  extractKeywords: (content: string, translation: string) => 
    request<string[]>('/poems/extract-keywords', { 
      method: 'POST', 
      body: JSON.stringify({ content, translation }) 
    })
}

// ==================== 批量任务API ====================
export const batchApi = {
  generate: (data: {
    titles: string[]
    defaultAuthor?: string
    defaultDynasty?: string
    autoSubmitReview?: boolean
    defaultIsFree?: boolean
  }) => request<BatchTask>('/batch/generate', { method: 'POST', body: JSON.stringify(data) }),
  
  review: (poemIds: number[]) => 
    request<BatchTask>('/batch/review', { method: 'POST', body: JSON.stringify({ poemIds }) }),
  
  getProgress: (taskId: number) => request<BatchTask>(`/batch/task/${taskId}`),
  
  list: (params?: { type?: string; page?: number; size?: number }) => {
    const query = new URLSearchParams(params as any).toString()
    return request<BatchTask[]>(`/batch/tasks${query ? '?' + query : ''}`)
  },
  
  approve: (poemIds: number[]) => 
    request<void>('/batch/approve', { method: 'POST', body: JSON.stringify(poemIds) }),
  
  delete: (poemIds: number[]) => 
    request<void>('/batch/delete', { method: 'POST', body: JSON.stringify(poemIds) })
}

// ==================== 书籍目录API ====================
export const bookApi = {
  generateTitles: (bookName: string, expectedCount?: number, maxAttempts = 3) => 
    request<{ taskId: number; status: string }>('/books/titles', { 
      method: 'POST', 
      body: JSON.stringify({ bookName, expectedCount, maxAttempts }) 
    }),
  
  getTaskProgress: (taskId: number) => 
    request<{ taskId: number; status: string; titles?: BookTitle[]; count?: number }>(`/books/titles/task/${taskId}`),
  
  confirmTitles: (taskId: number, titles: BookTitle[]) => 
    request<void>(`/books/titles/${taskId}/confirm`, { method: 'POST', body: JSON.stringify(titles) }),
  
  exportCsv: async (taskId: number) => {
    const res = await fetch(`${BASE_URL}/books/titles/export/${taskId}`)
    return res.text()
  }
}

// ==================== 诗人API ====================
export const poetApi = {
  list: () => request<Poet[]>('/poets'),
  get: (id: number) => request<Poet>(`/poets/${id}`),
  create: (data: Partial<Poet>) => request<Poet>('/poets', { method: 'POST', body: JSON.stringify(data) }),
  update: (id: number, data: Partial<Poet>) => request<Poet>(`/poets/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  delete: (id: number) => request<void>(`/poets/${id}`, { method: 'DELETE' })
}

// ==================== 标签API ====================
export const tagApi = {
  list: () => request<Tag[]>('/tags'),
  get: (id: number) => request<Tag>(`/tags/${id}`),
  create: (data: Partial<Tag>) => request<Tag>('/tags', { method: 'POST', body: JSON.stringify(data) }),
  update: (id: number, data: Partial<Tag>) => request<Tag>(`/tags/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  delete: (id: number) => request<void>(`/tags/${id}`, { method: 'DELETE' })
}

// ==================== 文件上传API ====================
export const fileApi = {
  uploadImage: async (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    
    const res = await fetch(`${BASE_URL}/files/image`, {
      method: 'POST',
      body: formData
    })
    
    if (!res.ok) throw new Error('图片上传失败')
    
    const data = await res.json()
    return data.url
  },
  
  uploadAudio: async (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    
    const res = await fetch(`${BASE_URL}/files/audio`, {
      method: 'POST',
      body: formData
    })
    
    if (!res.ok) throw new Error('音频上传失败')
    
    const data = await res.json()
    return data.url
  }
}

// ==================== 系统配置API ====================
export const configApi = {
  getAll: () => request<{ configKey: string; configValue: string }[]>('/config'),
  get: (key: string) => request<{ configKey: string; configValue: string }>(`/config/${key}`),
  update: (key: string, value: string) => 
    request<void>(`/config/${key}`, { method: 'PUT', body: JSON.stringify({ value }) })
}
