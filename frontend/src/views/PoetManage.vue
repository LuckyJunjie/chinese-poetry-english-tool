<template>
  <div class="poet-manage">
    <el-card>
      <template #header>
        <div class="header-row">
          <span>诗人管理</span>
          <el-button type="primary" @click="showDialog()">新增诗人</el-button>
        </div>
      </template>
      
      <el-table :data="poets" v-loading="loading">
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="dynasty" label="朝代" width="100" />
        <el-table-column prop="bio" label="简介" />
        <el-table-column prop="poemCount" label="诗歌数量" width="100" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="showDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="deletePoet(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑诗人' : '新增诗人'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="朝代">
          <el-select v-model="form.dynasty" placeholder="选择朝代">
            <el-option label="唐" value="唐" />
            <el-option label="宋" value="宋" />
            <el-option label="元" value="元" />
            <el-option label="明" value="明" />
            <el-option label="清" value="清" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.bio" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePoet">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { poetApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Poet } from '@/api/types'

const poets = ref<(Poet & { poemCount?: number })[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<Poet>>({})

onMounted(() => {
  fetchList()
})

async function fetchList() {
  loading.value = true
  try {
    poets.value = await poetApi.list()
  } catch (e) {
    console.error('获取列表失败', e)
  } finally {
    loading.value = false
  }
}

function showDialog(row?: Poet) {
  if (row) {
    form.value = { ...row }
    isEdit.value = true
  } else {
    form.value = {}
    isEdit.value = false
  }
  dialogVisible.value = true
}

async function savePoet() {
  try {
    if (isEdit.value) {
      await poetApi.update(form.value.id!, form.value)
    } else {
      await poetApi.create(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchList()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

async function deletePoet(id: number) {
  try {
    await ElMessageBox.confirm('确定要删除这位诗人吗?', '提示', { type: 'warning' })
    await poetApi.delete(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}
</script>

<style lang="scss" scoped>
.poet-manage {
  .header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
