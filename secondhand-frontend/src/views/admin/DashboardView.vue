<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const logout = async () => {
  authStore.clearAuth()
  await router.push('/login')
}
</script>

<template>
  <div class="page">
    <el-card header="管理员后台">
      <p>欢迎你，{{ authStore.userInfo?.username || '管理员' }}</p>
      <p>当前角色：{{ authStore.userInfo?.role || '未知' }}</p>
      <div class="actions">
        <el-button @click="router.push('/user')">前往用户页面</el-button>
        <el-button type="danger" @click="logout">退出登录</el-button>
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

.actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}
</style>
