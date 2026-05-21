<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { UploadFile } from 'element-plus'
import {
  addCategoryByAdmin,
  deleteCategoryByAdmin,
  updateCategoryByAdmin,
} from '../../api/admin'
import { getCategoryList, type Category } from '../../api/product'
import { batchUploadFile } from '../../api/file'

const list = ref<Category[]>([])
const visible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive<Category>({ name: '', parentId: 0, level: 1, sortOrder: 1, status: 1, icon: '' })

const load = async () => {
  const res = await getCategoryList()
  list.value = res.data || []
}

const openCreate = () => {
  editingId.value = null
  Object.assign(form, { id: undefined, name: '', parentId: 0, level: 1, sortOrder: 1, status: 1, icon: '' })
  visible.value = true
}

const openEdit = (row: Category) => {
  editingId.value = row.id || null
  Object.assign(form, row)
  visible.value = true
}

const submit = async () => {
  if (editingId.value) {
    await updateCategoryByAdmin(editingId.value, { ...form, id: editingId.value })
  } else {
    await addCategoryByAdmin(form)
  }
  ElMessage.success('操作成功')
  visible.value = false
  await load()
}

const remove = async (id?: number) => {
  if (!id) return
  await deleteCategoryByAdmin(id)
  ElMessage.success('删除成功')
  await load()
}

const uploadIcon = async (file: File) => {
  const res = await batchUploadFile([file])
  form.icon = res.data?.[0]?.url || ''
}

const handleIconChange = async (file: UploadFile) => {
  if (!file.raw) return
  await uploadIcon(file.raw)
}

onMounted(load)
</script>

<template>
  <div class="admin-page th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">分类管理</h1>
      <p class="th-page-subtitle">维护商品分类体系</p>
    </div>
  <el-card shadow="hover">
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>分类管理</span>
        <el-button type="primary" @click="openCreate">新增分类</el-button>
      </div>
    </template>

    <el-table :data="list" row-key="id">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="分类名" />
      <el-table-column prop="level" label="层级" width="80" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="图标" width="120">
        <template #default="{ row }"><el-image v-if="row.icon" :src="row.icon" style="width: 28px; height: 28px" /></template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="visible" :title="editingId ? '编辑分类' : '新增分类'" width="540px">
    <el-form label-width="100px">
      <el-form-item label="分类名"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="父级ID"><el-input-number v-model="form.parentId" :min="0" /></el-form-item>
      <el-form-item label="层级"><el-input-number v-model="form.level" :min="1" :max="2" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="1" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="分类图标">
        <el-upload :auto-upload="false" :show-file-list="false" :on-change="handleIconChange">
          <el-button>上传图标</el-button>
        </el-upload>
        <el-image v-if="form.icon" :src="form.icon" style="width: 40px; height: 40px; margin-left: 12px" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="submit">保存</el-button>
    </template>
  </el-dialog>
  </div>
</template>
