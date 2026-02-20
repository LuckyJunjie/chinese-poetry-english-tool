<template>
  <div class="tag-manage">
    <el-card>
      <template #header>
        <div class="header-row">
          <span>标签管理</span>
          <el-button type="primary" @click="showDialog()">新增标签</el-button>
        </div>
      </template>
      
      <el-table :data="tags" v-loading="loading">
        <el-table-column prop="nameCn" label="中文名" />
        <el-table-column prop="nameEn" label="英文名" />
        <el-table-column label="颜色" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.color }">●</span>
            {{ row.color }}
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="showDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="deleteTag(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑标签' : '新增标签'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="中文名" required>
          <el-input v-model="form.nameCn" />
        </el-form-item>
        <el-form-item label="英文名" required>
          <el-input v-model="form.nameEn" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="如: leaf, heart" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTag">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { tagApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Tag } from '@/api/types'

const tags = ref<Tag[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<Tag>>({})

onMounted(() => {
  fetchList()
})

async function fetchList() {
  loading.value = true
  try {
    tags.value = await tagApi.list()
  } catch (e) {
    console.error('获取列表失败', e)
  } finally {
    loading.value = false
  }
}

function showDialog(row?: Tag) {
  if (row) {
    form.value = { ...row }
    isEdit.value = true
  } else {
    form.value = { color: '#1B2A4A' }
    isEdit.value = false
  }
  dialogVisible.value = true
}

async function saveTag() {
  try {
    if (isEdit.value) {
      await tagApi.update(form.value.id!, form.value)
    } else {
      await tagApi.create(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchList()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

async function deleteTag(id: number) {
  try {
    await ElMessageBox.confirm('确定要删除这个标签吗?', '提示', { type: 'warning' })
    await tagApi.delete(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}
</script>

<style lang="scss" scoped>
.tag-manage {
  .header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
