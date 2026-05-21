<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const loginAsUser = async () => {
  authStore.setToken('mock-user-token')
  authStore.setUserInfo({
    id: '1',
    username: 'normal_user',
    role: 'user',
  })
  ElMessage.success('用户登录成功')
  await router.push('/user')
}

const loginAsAdmin = async () => {
  authStore.setToken('mock-admin-token')
  authStore.setUserInfo({
    id: '2',
    username: 'admin_user',
    role: 'admin',
  })
  ElMessage.success('管理员登录成功')
  await router.push('/admin')
}
</script>

<template>
  <div class="page">
    <el-card class="card" header="登录页">
      <p>请选择身份进行示例登录：</p>
      <div class="actions">
        <el-button type="primary" @click="loginAsUser">以用户身份登录</el-button>
        <el-button type="success" @click="loginAsAdmin">以管理员身份登录</el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.page {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
}

.card {
  width: 420px;
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}
</style>
