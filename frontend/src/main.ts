import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { useLoadingStore } from './stores/loading'
import './styles/main.scss'

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

// 全局挂载 loading
const loadingStore = useLoadingStore()
app.config.globalProperties.$loading = {
  show: (text: string) => loadingStore.show(text),
  hide: () => loadingStore.hide()
}

app.mount('#app')
