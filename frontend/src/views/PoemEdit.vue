<template>
  <div class="poem-edit">
    <el-row :gutter="20">
      <!-- 左侧编辑区 -->
      <el-col :span="14">
        <el-card class="edit-form">
          <!-- 基础信息组 -->
          <div class="form-section">
            <h4>基础信息</h4>
            <el-form :model="form" label-width="100px">
              <el-form-item label="中文标题" required>
                <el-input v-model="form.titleCn" placeholder="如：静夜思" />
              </el-form-item>
              <el-form-item label="英文标题">
                <el-input v-model="form.titleEn" placeholder="如：Thoughts in the Silent Night" />
              </el-form-item>
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="诗人">
                    <el-select v-model="form.author" placeholder="选择诗人" filterable allow-create>
                      <el-option v-for="p in poets" :key="p.name" :label="p.name" :value="p.name" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="朝代">
                    <el-select v-model="form.dynasty" placeholder="选择朝代">
                      <el-option label="唐" value="唐" />
                      <el-option label="宋" value="宋" />
                      <el-option label="元" value="元" />
                      <el-option label="明" value="明" />
                      <el-option label="清" value="清" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="标签">
                <el-select v-model="form.tagIds" multiple placeholder="选择标签">
                  <el-option v-for="t in tags" :key="t.id" :label="t.nameCn" :value="t.id" />
                </el-select>
              </el-form-item>
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="难度">
                    <el-rate v-model="form.difficulty" :max="5" show-text :texts="['简单', '较简单', '中等', '较难', '困难']" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="免费">
                    <el-switch v-model="form.isFree" :disabled="!form.isFree && freeCount >= 5" />
                    <span class="hint">（免费诗歌上限5首，当前{{ freeCount }}首）</span>
                  </el-form-item>
                </el-col>
              </el-row>
            </el-form>
          </div>
          
          <!-- 原文与翻译组 -->
          <div class="form-section">
            <h4>原文与翻译</h4>
            <el-form :model="form" label-width="100px">
              <el-form-item label="中文原文" required>
                <el-input v-model="form.contentCn" type="textarea" :rows="6" placeholder="请输入古诗原文" />
                <div class="char-count">{{ form.contentCn?.length || 0 }} 字</div>
              </el-form-item>
              <el-form-item label="英文翻译">
                <el-input v-model="form.translationDraft" type="textarea" :rows="6" placeholder="英文翻译" />
                <div class="ai-actions">
                  <el-button type="primary" size="small" @click="generateTranslation">
                    <MagicStick /> AI生成翻译
                  </el-button>
                  <el-button size="small" @click="optimizeTranslation">
                    <MagicStick /> 🪄 AI优化
                  </el-button>
                </div>
              </el-form-item>
            </el-form>
          </div>
          
          <!-- 拼音组 -->
          <div class="form-section">
            <h4>拼音</h4>
            <el-form label-width="100px">
              <el-form-item label="拼音">
                <div class="pinyin-display">
                  {{ displayPinyin }}
                </div>
                <div class="ai-actions">
                  <el-button type="primary" size="small" @click="generatePinyin">
                    <MagicStick /> 生成拼音
                  </el-button>
                </div>
              </el-form-item>
            </el-form>
          </div>
          
          <!-- 生词组 -->
          <div class="form-section">
            <h4>生词</h4>
            <el-form label-width="100px">
              <el-form-item label="生词列表">
                <el-tag
                  v-for="(word, index) in keywords"
                  :key="index"
                  closable
                  @close="removeKeyword(index)"
                  class="keyword-tag"
                >
                  {{ word }}
                </el-tag>
                <el-input
                  v-if="newKeywordVisible"
                  ref="newKeywordInput"
                  v-model="newKeyword"
                  size="small"
                  @keyup.enter="addKeyword"
                  @blur="addKeyword"
                  class="new-keyword-input"
                />
                <el-button v-else size="small" @click="showNewKeywordInput">+ 添加</el-button>
                <el-button type="primary" size="small" @click="extractKeywords">
                  <MagicStick /> AI推荐
                </el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <!-- 文化小贴士组 -->
          <div class="form-section">
            <h4>文化小贴士</h4>
            <el-form label-width="100px">
              <el-form-item label="贴士内容">
                <el-input v-model="form.culturalTip" type="textarea" :rows="4" placeholder="介绍诗歌背景、文化含义等" />
                <div class="char-count">{{ form.culturalTip?.length || 0 }} 词（建议20-100）</div>
                <div class="ai-actions">
                  <el-button type="primary" size="small" @click="generateTip">
                    <MagicStick /> AI生成
                  </el-button>
                  <el-button size="small" @click="optimizeTip('friendly')">
                    🪄 更亲切
                  </el-button>
                  <el-button size="small" @click="optimizeTip('concise')">
                    🪄 更简短
                  </el-button>
                  <el-button size="small" @click="optimizeTip('child')">
                    🪄 适合儿童
                  </el-button>
                </div>
              </el-form-item>
            </el-form>
          </div>
          
          <!-- 底部操作 -->
          <div class="form-actions">
            <el-button @click="$router.back()">取消</el-button>
            <el-button @click="saveDraft">保存草稿</el-button>
            <el-button type="warning" @click="submitReview" :loading="reviewing">
              提交审核
            </el-button>
            <el-button type="success" @click="publish" :disabled="!canPublish">
              发布
            </el-button>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧预览区 -->
      <el-col :span="10">
        <el-card class="preview-card">
          <template #header>
            <span>实时预览</span>
          </template>
          <div class="preview-content">
            <h2>{{ form.titleCn || '标题' }}</h2>
            <p class="author">{{ form.author }} · {{ form.dynasty }}</p>
            <div class="poem-content">
              <p v-for="(line, i) in (form.contentCn || '').split('\n')" :key="i">{{ line }}</p>
            </div>
            <div class="translation">
              <h4>Translation</h4>
              <p>{{ form.translationDraft || '翻译将在此处显示...' }}</p>
            </div>
            <div class="pinyin">
              <h4>Pinyin</h4>
              <p>{{ displayPinyin || '拼音...' }}</p>
            </div>
            <div class="keywords" v-if="keywords.length">
              <h4>Keywords</h4>
              <el-tag v-for="w in keywords" :key="w" size="small">{{ w }}</el-tag>
            </div>
            <div class="tip" v-if="form.culturalTip">
              <h4>Cultural Tip</h4>
              <p>{{ form.culturalTip }}</p>
            </div>
          </div>
        </el-card>
        
        <!-- 审核结果 -->
        <el-card class="review-panel" v-if="reviewReport">
          <template #header>
            <span>LLM审核结果</span>
          </template>
          <div class="review-grade">
            <span class="grade" :class="'grade-' + reviewReport.overallGrade">
              {{ reviewReport.overallGrade }}
            </span>
          </div>
          <div class="review-dimensions">
            <div class="dimension" v-for="(dim, key) in reviewDimensions" :key="key">
              <span class="dim-name">{{ dim.name }}</span>
              <span class="dim-status" :class="'status-' + dim.status">
                {{ dim.status === 'pass' ? '✅' : dim.status === 'warning' ? '⚠️' : '❌' }}
              </span>
              <span class="dim-score">{{ dim.score }}/10</span>
            </div>
          </div>
          <div class="review-suggestions" v-if="reviewReport.suggestions?.length">
            <h4>建议</h4>
            <ul>
              <li v-for="(s, i) in reviewReport.suggestions" :key="i">{{ s }}</li>
            </ul>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { poemApi } from '@/api'
import { useAppStore } from '@/stores/app'
import { ElMessage } from 'element-plus'
import type { Poem, LlmReviewResponse } from '@/api/types'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

const poemId = computed(() => Number(route.params.id))

const form = ref<Partial<Poem>>({
  titleCn: '',
  titleEn: '',
  author: '',
  dynasty: '',
  contentCn: '',
  pinyinJson: '',
  translationDraft: '',
  culturalTip: '',
  difficulty: 1,
  isFree: false,
  tagIds: [],
  status: 'draft'
})

const poets = computed(() => appStore.poets)
const tags = computed(() => appStore.tags)
const freeCount = ref(0)

// 生词
const keywords = ref<string[]>([])
const newKeywordVisible = ref(false)
const newKeyword = ref('')
const newKeywordInput = ref<HTMLInputElement>()

// 拼音显示
const displayPinyin = computed(() => {
  if (!form.value.pinyinJson) return ''
  try {
    const arr = JSON.parse(form.value.pinyinJson)
    return arr.join(' ')
  } catch {
    return form.value.pinyinJson
  }
})

// 审核
const reviewing = ref(false)
const reviewReport = ref<LlmReviewResponse | null>(null)

const reviewDimensions = computed(() => {
  if (!reviewReport.value) return []
  return [
    { name: '翻译准确性', key: 'translationAccuracy', ...reviewReport.value.translationAccuracy },
    { name: '翻译流畅度', key: 'translationFluency', ...reviewReport.value.translationFluency },
    { name: '文化贴士', key: 'culturalTipQuality', ...reviewReport.value.culturalTipQuality },
    { name: '拼音准确', key: 'pinyinAccuracy', ...reviewReport.value.pinyinAccuracy },
    { name: '生词合理', key: 'keywords', ...reviewReport.value.keywords }
  ]
})

const canPublish = computed(() => {
  return reviewReport.value?.overallGrade === 'A' || reviewReport.value?.overallGrade === 'B'
})

onMounted(async () => {
  await appStore.fetchPoets()
  await appStore.fetchTags()
  
  if (poemId.value) {
    try {
      const poem = await poemApi.get(poemId.value)
      form.value = poem
      if (poem.keywords) {
        keywords.value = typeof poem.keywords === 'string' ? JSON.parse(poem.keywords) : poem.keywords
      }
      if (poem.llmReviewReport) {
        reviewReport.value = typeof poem.llmReviewReport === 'string' 
          ? JSON.parse(poem.llmReviewReport) 
          : poem.llmReviewReport
      }
    } catch (e) {
      ElMessage.error('获取诗歌失败')
    }
  }
})

async function generatePinyin() {
  if (!form.value.contentCn) {
    return ElMessage.warning('请先输入原文')
  }
  try {
    const pinyin = await poemApi.generatePinyin(form.value.contentCn)
    form.value.pinyinJson = pinyin
    ElMessage.success('拼音生成成功')
  } catch (e) {
    ElMessage.error('生成失败')
  }
}

async function generateTranslation() {
  if (!form.value.contentCn) {
    return ElMessage.warning('请先输入原文')
  }
  try {
    const translation = await poemApi.generateTranslation(form.value.contentCn)
    form.value.translationDraft = translation
    ElMessage.success('翻译生成成功')
  } catch (e) {
    ElMessage.error('生成失败')
  }
}

async function optimizeTranslation() {
  if (!form.value.contentCn || !form.value.translationDraft) {
    return ElMessage.warning('请先输入原文和翻译')
  }
  try {
    const optimized = await poemApi.optimize(poemId.value || 0, 'translation')
    form.value.translationDraft = optimized.translationDraft
    ElMessage.success('翻译优化成功')
  } catch (e) {
    ElMessage.error('优化失败')
  }
}

async function extractKeywords() {
  if (!form.value.contentCn || !form.value.translationDraft) {
    return ElMessage.warning('请先输入原文和翻译')
  }
  try {
    const words = await poemApi.extractKeywords(form.value.contentCn, form.value.translationDraft)
    keywords.value = [...new Set([...keywords.value, ...words])]
    ElMessage.success(`已添加 ${words.length} 个生词`)
  } catch (e) {
    ElMessage.error('提取失败')
  }
}

async function generateTip() {
  if (!form.value.contentCn) {
    return ElMessage.warning('请先输入原文')
  }
  try {
    const tip = await poemApi.generateTip(form.value.contentCn)
    form.value.culturalTip = tip
    ElMessage.success('贴士生成成功')
  } catch (e) {
    ElMessage.error('生成失败')
  }
}

async function optimizeTip(style: string) {
  if (!form.value.contentCn) {
    return ElMessage.warning('请先输入原文')
  }
  try {
    const optimized = await poemApi.optimize(poemId.value || 0, 'culturalTip')
    form.value.culturalTip = optimized.culturalTip
    ElMessage.success('贴士优化成功')
  } catch (e) {
    ElMessage.error('优化失败')
  }
}

function removeKeyword(index: number) {
  keywords.value.splice(index, 1)
}

function showNewKeywordInput() {
  newKeywordVisible.value = true
  nextTick(() => {
    newKeywordInput.value?.focus()
  })
}

function addKeyword() {
  if (newKeyword.value.trim()) {
    keywords.value.push(newKeyword.value.trim())
  }
  newKeywordVisible.value = false
  newKeyword.value = ''
}

async function saveDraft() {
  try {
    form.value.keywords = keywords.value
    if (poemId.value) {
      await poemApi.update(poemId.value, form.value)
    } else {
      await poemApi.create(form.value)
    }
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

async function submitReview() {
  if (!poemId.value) {
    return ElMessage.warning('请先保存')
  }
  reviewing.value = true
  try {
    reviewReport.value = await poemApi.submitReview(poemId.value)
    ElMessage.success('审核完成')
  } catch (e) {
    ElMessage.error('审核失败')
  } finally {
    reviewing.value = false
  }
}

async function publish() {
  if (!poemId.value) {
    return ElMessage.warning('请先保存')
  }
  try {
    await poemApi.publish(poemId.value)
    ElMessage.success('发布成功')
    router.push('/poems')
  } catch (e) {
    ElMessage.error('发布失败')
  }
}
</script>

<style lang="scss" scoped>
.poem-edit {
  .form-section {
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #eee;
    
    h4 {
      margin-bottom: 16px;
      color: #1B2A4A;
    }
  }
  
  .char-count {
    text-align: right;
    color: #909399;
    font-size: 12px;
    margin-top: 4px;
  }
  
  .ai-actions {
    margin-top: 8px;
    display: flex;
    gap: 8px;
  }
  
  .pinyin-display {
    padding: 12px;
    background: #f5f7fa;
    border-radius: 4px;
    line-height: 2;
  }
  
  .keyword-tag {
    margin-right: 8px;
    margin-bottom: 8px;
  }
  
  .new-keyword-input {
    width: 100px;
    margin-right: 8px;
  }
  
  .hint {
    margin-left: 8px;
    color: #909399;
    font-size: 12px;
  }
  
  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 16px;
  }
  
  .preview-card {
    position: sticky;
    top: 20px;
    
    .preview-content {
      h2 {
        text-align: center;
        color: #1B2A4A;
        margin-bottom: 8px;
      }
      
      .author {
        text-align: center;
        color: #909399;
        margin-bottom: 16px;
      }
      
      .poem-content {
        font-size: 16px;
        line-height: 2;
        margin-bottom: 16px;
      }
      
      .translation, .pinyin, .keywords, .tip {
        margin-bottom: 16px;
        
        h4 {
          color: #1B2A4A;
          margin-bottom: 8px;
          font-size: 14px;
        }
      }
      
      .keywords .el-tag {
        margin-right: 8px;
        margin-bottom: 8px;
      }
    }
  }
  
  .review-panel {
    margin-top: 20px;
    
    .review-grade {
      text-align: center;
      margin-bottom: 16px;
      
      .grade {
        font-size: 48px;
        font-weight: bold;
        
        &.grade-A { color: #67c23a; }
        &.grade-B { color: #409eff; }
        &.grade-C { color: #e6a23c; }
        &.grade-D { color: #f56c6c; }
      }
    }
    
    .review-dimensions {
      .dimension {
        display: flex;
        align-items: center;
        padding: 8px 0;
        border-bottom: 1px solid #f0f0f0;
        
        .dim-name { flex: 1; }
        .dim-status { margin-right: 8px; }
        .dim-score { color: #909399; }
      }
    }
    
    .review-suggestions {
      margin-top: 16px;
      
      h4 {
        color: #e6a23c;
        margin-bottom: 8px;
      }
      
      li {
        color: #606266;
        margin-bottom: 4px;
      }
    }
  }
}
</style>
