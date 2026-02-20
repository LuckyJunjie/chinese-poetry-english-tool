// 类型定义

export interface DashboardData {
  totalPoems: number
  publishedPoems: number
  draftPoems: number
  pendingReviewPoems: number
  recent7DaysCount: number
  pendingTasks: number
  runningBatchTasks: number
}

export interface Poem {
  id?: number
  titleCn: string
  titleEn?: string
  author?: string
  dynasty?: string
  contentCn: string
  pinyinJson?: string
  translationDraft?: string
  translationPublished?: string
  keywords?: string[]
  culturalTip?: string
  audioUrl?: string
  imageUrl?: string
  status: 'draft' | 'pending_review' | 'reviewed' | 'published'
  difficulty?: number
  isFree?: boolean
  llmReviewReport?: string
  llmReviewStatus?: string
  tagIds?: number[]
  createdAt?: string
  updatedAt?: string
}

export interface Poet {
  id?: number
  name: string
  dynasty?: string
  bio?: string
}

export interface Tag {
  id?: number
  nameCn: string
  nameEn: string
  color?: string
  icon?: string
}

export interface LlmReviewResponse {
  overallGrade: 'A' | 'B' | 'C' | 'D'
  translationAccuracy: ReviewDimension
  translationFluency: ReviewDimension
  culturalTipQuality: ReviewDimension
  pinyinAccuracy: ReviewDimension
  keywords: ReviewDimension
  overall: ReviewDimension
  suggestions: string[]
}

export interface ReviewDimension {
  status: 'pass' | 'warning' | 'fail'
  score: number
  suggestion?: string
}

export interface BatchTask {
  taskId: number
  type: 'generate' | 'review'
  status: 'pending' | 'running' | 'completed' | 'failed'
  total: number
  completed: number
  failed: number
}

export interface BookTitle {
  title: string
  author: string
  dynasty: string
}
