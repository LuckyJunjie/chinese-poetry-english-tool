// Loading 状态管理
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useLoadingStore = defineStore('loading', () => {
  const loading = ref(false)
  const loadingText = ref('')
  
  function show(text = '加载中...') {
    loading.value = true
    loadingText.value = text
  }
  
  function hide() {
    loading.value = false
    loadingText.value = ''
  }
  
  return {
    loading,
    loadingText,
    show,
    hide
  }
})
