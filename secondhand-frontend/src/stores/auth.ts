import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { EntityId } from '../types/id'
import { toIdString } from '../utils/id'

export interface UserInfo {
  id: EntityId
  username: string
  /** 展示用昵称，优先于 username */
  nickname?: string
  avatar?: string
  role: 'user' | 'admin'
}

const USER_TOKEN_KEY = 'user_token'
const USER_INFO_KEY = 'user_info'
const ADMIN_TOKEN_KEY = 'admin_token'
const ADMIN_INFO_KEY = 'admin_info'

const loadToken = (key: string) => localStorage.getItem(key) || ''

const loadUserInfo = (key: string): UserInfo | null => {
  try {
    const raw = localStorage.getItem(key)
    if (!raw) return null
    const parsed = JSON.parse(raw) as UserInfo
    const id = toIdString(parsed?.id)
    if (parsed && id && parsed.username && parsed.role) {
      return { ...parsed, id }
    }
    return null
  } catch {
    return null
  }
}

const saveToken = (key: string, value: string) => {
  if (value) localStorage.setItem(key, value)
  else localStorage.removeItem(key)
}

const saveUserInfo = (key: string, value: UserInfo | null) => {
  if (value) localStorage.setItem(key, JSON.stringify(value))
  else localStorage.removeItem(key)
}

const migrateLegacyAuth = () => {
  const legacyToken = localStorage.getItem('token')
  const legacyInfo = localStorage.getItem('userInfo')
  if (legacyToken && !localStorage.getItem(USER_TOKEN_KEY) && !localStorage.getItem(ADMIN_TOKEN_KEY)) {
    const info = legacyInfo ? loadUserInfo('userInfo') : null
    if (info?.role === 'admin') {
      saveToken(ADMIN_TOKEN_KEY, legacyToken)
      if (info) saveUserInfo(ADMIN_INFO_KEY, info)
    } else {
      saveToken(USER_TOKEN_KEY, legacyToken)
      if (info) saveUserInfo(USER_INFO_KEY, info)
    }
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
}

migrateLegacyAuth()

export const useAuthStore = defineStore('auth', () => {
  const userToken = ref(loadToken(USER_TOKEN_KEY))
  const userInfo = ref<UserInfo | null>(loadUserInfo(USER_INFO_KEY))
  const adminToken = ref(loadToken(ADMIN_TOKEN_KEY))
  const adminInfo = ref<UserInfo | null>(loadUserInfo(ADMIN_INFO_KEY))

  const isUserLoggedIn = computed(() => Boolean(userToken.value))
  const isAdminLoggedIn = computed(
    () => Boolean(adminToken.value) && adminInfo.value?.role === 'admin',
  )

  /** 用户端路由守卫：仅检查用户 token */
  const isLoggedIn = computed(() => isUserLoggedIn.value)
  const isAdmin = computed(() => isAdminLoggedIn.value)

  const setUserToken = (value: string) => {
    userToken.value = value
    saveToken(USER_TOKEN_KEY, value)
  }

  const setUserInfo = (value: UserInfo | null) => {
    userInfo.value = value
    saveUserInfo(USER_INFO_KEY, value)
  }

  const setAdminToken = (value: string) => {
    adminToken.value = value
    saveToken(ADMIN_TOKEN_KEY, value)
  }

  const setAdminInfo = (value: UserInfo | null) => {
    adminInfo.value = value
    saveUserInfo(ADMIN_INFO_KEY, value)
  }

  const clearUserAuth = () => {
    userToken.value = ''
    userInfo.value = null
    saveToken(USER_TOKEN_KEY, '')
    saveUserInfo(USER_INFO_KEY, null)
  }

  const clearAdminAuth = () => {
    adminToken.value = ''
    adminInfo.value = null
    saveToken(ADMIN_TOKEN_KEY, '')
    saveUserInfo(ADMIN_INFO_KEY, null)
  }

  const clearAuth = () => {
    clearUserAuth()
    clearAdminAuth()
  }

  const getTokenForRequest = (pathname = window.location.pathname) =>
    pathname.startsWith('/admin') ? adminToken.value : userToken.value

  return {
    userToken,
    userInfo,
    adminToken,
    adminInfo,
    isUserLoggedIn,
    isAdminLoggedIn,
    isLoggedIn,
    isAdmin,
    setUserToken,
    setUserInfo,
    setAdminToken,
    setAdminInfo,
    clearUserAuth,
    clearAdminAuth,
    clearAuth,
    getTokenForRequest,
    // 兼容旧调用（逐步迁移到 setUserToken / setAdminToken）
    setToken: setUserToken,
    token: userToken,
  }
})
