<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import {
  DataAnalysis,
  User,
  Goods,
  List,
  Service,
  Menu as MenuIcon,
  Warning,
  SwitchButton,
} from '@element-plus/icons-vue'
import { adminLogout } from '../api/admin'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const menuItems = [
  { path: '/admin/dashboard', label: '数据控制台', icon: DataAnalysis },
  { path: '/admin/users', label: '用户管理', icon: User },
  { path: '/admin/product-audit', label: '商品审核', icon: Goods },
  { path: '/admin/orders', label: '订单管理', icon: List },
  { path: '/admin/aftersales', label: '售后仲裁', icon: Service },
  { path: '/admin/categories', label: '分类管理', icon: MenuIcon },
  { path: '/admin/reports', label: '举报管理', icon: Warning },
]

const logout = async () => {
  await adminLogout()
  authStore.clearAdminAuth()
  await router.push('/admin/login')
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="var(--sidebar-width)" class="aside">
      <div class="logo">
        <span class="logo-mark">T</span>
        <div class="logo-text">
          <span class="logo-title">TradeHub</span>
          <span class="logo-sub">管理后台</span>
        </div>
      </div>
      <el-menu :default-active="route.path" router class="menu">
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="right-panel">
      <el-header class="header">
        <div class="header-left">
          <span class="breadcrumb">运营管理</span>
        </div>
        <div class="header-right">
          <span class="admin-name">
            <el-icon><User /></el-icon>
            {{ authStore.adminInfo?.username || 'admin' }}
          </span>
          <el-button class="logout-btn" :icon="SwitchButton" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="admin-page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}

.aside {
  background: linear-gradient(180deg, var(--th-navy-900) 0%, var(--th-navy-800) 100%);
  border-right: none;
  box-shadow: 4px 0 24px rgba(10, 22, 40, 0.15);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-mark {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: rgba(201, 162, 39, 0.2);
  color: var(--th-gold-400);
  font-size: 20px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-title {
  display: block;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  letter-spacing: -0.02em;
}

.logo-sub {
  display: block;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 2px;
}

.menu {
  background: transparent !important;
  border-right: none !important;
  padding: 12px 10px;
}

.menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.75) !important;
  border-radius: 8px;
  margin-bottom: 4px;
  height: 44px;
  transition: all var(--transition-fast);
}

.menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.08) !important;
  color: #fff !important;
}

.menu :deep(.el-menu-item.is-active) {
  background: rgba(201, 162, 39, 0.2) !important;
  color: var(--th-gold-300) !important;
  font-weight: 600;
}

.menu :deep(.el-menu-item .el-icon) {
  color: inherit;
}

.right-panel {
  background: var(--page-bg);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: var(--header-height);
  padding: 0 24px;
  background: var(--surface);
  border-bottom: 1px solid var(--border-light);
  box-shadow: 0 1px 0 rgba(15, 39, 68, 0.04);
}

.breadcrumb {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.admin-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: var(--text-secondary);
}

.logout-btn {
  color: var(--text-secondary);
  border: 1px solid var(--border);
}

.logout-btn:hover {
  color: var(--theme-danger);
  border-color: var(--theme-danger);
  background: rgba(192, 57, 43, 0.06);
}

.main {
  padding: 24px;
  background: var(--page-bg);
  min-height: calc(100vh - var(--header-height));
}

.admin-page-enter-active,
.admin-page-leave-active {
  transition: opacity 0.2s var(--ease-out);
}

.admin-page-enter-from,
.admin-page-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .aside {
    width: 72px !important;
  }

  .logo-text,
  .menu :deep(.el-menu-item span) {
    display: none;
  }

  .logo {
    justify-content: center;
    padding: 16px 8px;
  }
}
</style>
