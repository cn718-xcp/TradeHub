<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  House,
  Plus,
  ShoppingBag,
  Star,
  ChatDotRound,
  User,
  Menu,
} from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import { resolveMediaUrl } from '../utils/media'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const drawerVisible = ref(false)

const navAvatarSrc = computed(() => resolveMediaUrl(authStore.userInfo?.avatar))
const navAvatarLetter = computed(() => {
  const name =
    authStore.userInfo?.nickname?.trim() ||
    authStore.userInfo?.username?.trim() ||
    'U'
  return name.slice(0, 1)
})

const navItems = [
  { path: '/user', label: '市场', icon: House, exact: true },
  { path: '/user/publish', label: '发布', icon: Plus },
  { path: '/user/orders', label: '订单', icon: ShoppingBag },
  { path: '/user/favorites', label: '收藏', icon: Star },
  { path: '/user/messages', label: '消息', icon: ChatDotRound },
  { path: '/user/profile', label: '我的', icon: User },
]

const isActive = (path: string, exact?: boolean) => {
  if (exact) return route.path === path
  return route.path === path || route.path.startsWith(path + '/')
}

const navigate = async (path: string) => {
  drawerVisible.value = false
  await router.push(path)
}

const isHome = computed(() => route.path === '/user')
</script>

<template>
  <div class="user-layout">
    <header class="header">
      <div class="header-inner">
        <div class="brand" @click="navigate('/user')">
          <span class="brand-mark">T</span>
          <span class="brand-text">Trade<span class="brand-accent">Hub</span></span>
        </div>

        <nav class="nav-desktop">
          <button
            v-for="item in navItems"
            :key="item.path"
            type="button"
            class="nav-link"
            :class="{ active: isActive(item.path, item.exact) }"
            @click="navigate(item.path)"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </button>
        </nav>

        <div class="header-actions">
          <div class="profile-chip" @click="navigate('/user/profile')">
            <el-avatar :size="32" :src="navAvatarSrc">{{ navAvatarLetter }}</el-avatar>
          </div>
          <el-button class="menu-toggle" :icon="Menu" circle @click="drawerVisible = true" />
        </div>
      </div>
    </header>

    <main class="main" :class="{ 'main--flush': !isHome }">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <nav class="nav-mobile">
      <button
        v-for="item in navItems.slice(0, 5)"
        :key="item.path"
        type="button"
        class="nav-mobile-item"
        :class="{ active: isActive(item.path, item.exact) }"
        @click="navigate(item.path)"
      >
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.label }}</span>
      </button>
    </nav>

    <el-drawer v-model="drawerVisible" direction="rtl" size="280px" title="TradeHub">
      <div class="drawer-nav">
        <button
          v-for="item in navItems"
          :key="item.path"
          type="button"
          class="drawer-link"
          :class="{ active: isActive(item.path, item.exact) }"
          @click="navigate(item.path)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          {{ item.label }}
        </button>
      </div>
    </el-drawer>
  </div>
</template>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--page-bg);
}

.header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: var(--header-height);
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-light);
  box-shadow: 0 1px 0 rgba(15, 39, 68, 0.04);
}

.header-inner {
  max-width: var(--content-max);
  margin: 0 auto;
  height: 100%;
  padding: 0 var(--page-padding);
  display: flex;
  align-items: center;
  gap: 24px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
  transition: opacity var(--transition-fast);
}

.brand:hover {
  opacity: 0.85;
}

.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, var(--th-navy-700), var(--th-navy-800));
  color: var(--th-gold-400);
  font-size: 18px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(15, 39, 68, 0.2);
}

.brand-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--th-navy-800);
  letter-spacing: -0.03em;
}

.brand-accent {
  color: var(--th-gold-500);
}

.nav-desktop {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: var(--text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
  font-family: inherit;
}

.nav-link:hover {
  color: var(--th-navy-700);
  background: rgba(26, 58, 92, 0.06);
}

.nav-link.active {
  color: var(--th-navy-700);
  background: rgba(26, 58, 92, 0.1);
  font-weight: 600;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.profile-chip {
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.profile-chip:hover {
  transform: scale(1.05);
}

.menu-toggle {
  display: none;
}

.main {
  flex: 1;
  max-width: var(--content-max);
  width: 100%;
  margin: 0 auto;
  padding: var(--page-padding);
  padding-bottom: calc(var(--page-padding) + 72px);
}

.main--flush {
  padding-top: var(--page-padding);
}

.nav-mobile {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 99;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(12px);
  border-top: 1px solid var(--border-light);
  padding: 6px 8px calc(6px + env(safe-area-inset-bottom));
  justify-content: space-around;
}

.nav-mobile-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: 6px 10px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  font-size: 11px;
  cursor: pointer;
  border-radius: 8px;
  transition: all var(--transition-fast);
  font-family: inherit;
}

.nav-mobile-item .el-icon {
  font-size: 20px;
}

.nav-mobile-item.active {
  color: var(--th-navy-700);
  font-weight: 600;
}

.drawer-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.drawer-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--text-primary);
  font-size: 15px;
  cursor: pointer;
  text-align: left;
  font-family: inherit;
  transition: background var(--transition-fast);
}

.drawer-link:hover,
.drawer-link.active {
  background: rgba(26, 58, 92, 0.08);
  color: var(--th-navy-700);
  font-weight: 600;
}

.page-enter-active,
.page-leave-active {
  transition: opacity 0.22s var(--ease-out), transform 0.22s var(--ease-out);
}

.page-enter-from {
  opacity: 0;
  transform: translateY(6px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

@media (max-width: 900px) {
  .nav-desktop {
    display: none;
  }

  .menu-toggle {
    display: inline-flex;
  }
}

@media (max-width: 640px) {
  .nav-mobile {
    display: flex;
  }

  .brand-text {
    font-size: 18px;
  }
}
</style>
