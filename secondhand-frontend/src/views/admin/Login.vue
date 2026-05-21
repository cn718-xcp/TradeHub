<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminLogin } from '../../api/admin'
import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
})

const submit = async () => {
  loading.value = true
  try {
    const res = await adminLogin(form)
    authStore.setAdminToken(res.data || '')
    authStore.setAdminInfo({ id: '1', username: form.username || 'admin', role: 'admin' })
    ElMessage.success('登录成功')
    await router.push((route.query.redirect as string) || '/admin/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="th-auth-page">
    <el-card class="th-auth-card card">
      <div class="th-auth-brand">
        <div class="logo-mark">T</div>
        <h1>TradeHub</h1>
        <p>运营管理后台</p>
      </div>
      <el-form label-position="top" class="form">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入管理员账号" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" show-password placeholder="请输入密码" size="large" />
        </el-form-item>
        <el-button type="primary" class="full" size="large" :loading="loading" @click="submit">
          登录管理后台
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.card :deep(.el-card__body) {
  padding: 24px 28px 32px;
}

.form {
  margin-top: 8px;
}

.full {
  width: 100%;
  margin-top: 8px;
}
</style>
