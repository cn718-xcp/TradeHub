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
    <el-card header="用户端首页">
      <p>当前登录用户：{{ authStore.userInfo?.username || '未设置' }}</p>
      <p>角色：{{ authStore.userInfo?.role || '未知' }}</p>
      <div class="actions">
        <el-button type="primary" @click="router.push('/admin')">前往管理员页面（测试守卫）</el-button>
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
