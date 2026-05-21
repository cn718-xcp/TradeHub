<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  addAddress,
  deleteAddress,
  getAddressList,
  setDefaultAddress,
  updateAddress,
  type AddressDTO,
  type UserAddress,
} from '../../api/user'
import type { EntityId } from '../../types/id'

const loading = ref(false)
const list = ref<UserAddress[]>([])
const visible = ref(false)
const editingId = ref<EntityId | null>(null)

const form = reactive<AddressDTO>({
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0,
})

const resetForm = () => {
  form.receiverName = ''
  form.receiverPhone = ''
  form.province = ''
  form.city = ''
  form.district = ''
  form.detailAddress = ''
  form.isDefault = 0
  editingId.value = null
}

const load = async () => {
  loading.value = true
  try {
    const res = await getAddressList()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  resetForm()
  visible.value = true
}

const openEdit = (item: UserAddress) => {
  editingId.value = item.id
  form.receiverName = item.receiverName
  form.receiverPhone = item.receiverPhone
  form.province = item.province
  form.city = item.city
  form.district = item.district
  form.detailAddress = item.detailAddress
  form.isDefault = item.isDefault
  visible.value = true
}

const submit = async () => {
  if (editingId.value) {
    await updateAddress(editingId.value, form)
    ElMessage.success('地址已更新')
  } else {
    await addAddress(form)
    ElMessage.success('地址已新增')
  }
  visible.value = false
  await load()
}

const remove = async (id: EntityId) => {
  await deleteAddress(id)
  ElMessage.success('已删除')
  await load()
}

const makeDefault = async (id: EntityId) => {
  await setDefaultAddress(id)
  ElMessage.success('已设为默认地址')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">收货地址</h1>
      <p class="th-page-subtitle">管理您的收货地址信息</p>
    </div>
    <el-card shadow="hover" v-loading="loading">
      <template #header>
        <div class="header">
          <span>收货地址管理</span>
          <el-button type="primary" @click="openCreate">新增地址</el-button>
        </div>
      </template>

      <el-empty v-if="list.length === 0" description="暂无地址" />

      <el-card v-for="item in list" :key="item.id" class="addr" shadow="hover">
        <div class="row">
          <strong>{{ item.receiverName }}</strong>
          <el-tag v-if="item.isDefault === 1" type="success">默认</el-tag>
        </div>
        <p>{{ item.receiverPhone }}</p>
        <p>{{ item.province }}{{ item.city }}{{ item.district }} {{ item.detailAddress }}</p>
        <el-space>
          <el-button size="small" @click="openEdit(item)">编辑</el-button>
          <el-button size="small" @click="makeDefault(item.id)">设为默认</el-button>
          <el-button size="small" type="danger" @click="remove(item.id)">删除</el-button>
        </el-space>
      </el-card>
    </el-card>

    <el-dialog v-model="visible" :title="editingId ? '编辑地址' : '新增地址'" width="520px">
      <el-form label-width="90px">
        <el-form-item label="收货人"><el-input v-model="form.receiverName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.receiverPhone" /></el-form-item>
        <el-form-item label="省份"><el-input v-model="form.province" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="区县"><el-input v-model="form.district" /></el-form-item>
        <el-form-item label="详细地址"><el-input v-model="form.detailAddress" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
}
.addr {
  margin-bottom: 12px;
}
.row {
  display: flex;
  gap: 8px;
  align-items: center;
}
</style>
