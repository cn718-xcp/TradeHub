import { reactive } from 'vue'
import { getUserPublicProfiles } from '../api/user'
import { useAuthStore } from '../stores/auth'
import type { EntityId } from '../types/id'
import { sameId, toIdString } from '../utils/id'
import { fallbackUserLabel } from '../utils/userProfile'

const nameCache = reactive(new Map<string, string>())
const avatarCache = reactive(new Map<string, string>())
const inflight = new Map<string, Promise<void>>()

const cacheKey = (userId: EntityId) => toIdString(userId) ?? ''

const resolveSelfName = (): string => {
  const auth = useAuthStore()
  const info = auth.userInfo
  if (!info) return '用户'
  return info.nickname?.trim() || info.username?.trim() || fallbackUserLabel(info.id)
}

const resolveSelfAvatar = (): string | undefined => {
  const auth = useAuthStore()
  return auth.userInfo?.avatar?.trim() || undefined
}

export const useUserDisplayName = () => {
  const authStore = useAuthStore()

  const displayName = (userId: EntityId | null | undefined): string => {
    const key = cacheKey(userId ?? '')
    if (!key) return '用户'
    if (authStore.userInfo && sameId(userId, authStore.userInfo.id)) {
      return resolveSelfName()
    }
    return nameCache.get(key) ?? fallbackUserLabel(userId)
  }

  const displayAvatar = (userId: EntityId | null | undefined): string | undefined => {
    const key = cacheKey(userId ?? '')
    if (!key) return undefined
    if (authStore.userInfo && sameId(userId, authStore.userInfo.id)) {
      return resolveSelfAvatar()
    }
    return avatarCache.get(key)
  }

  const prefetch = async (userIds: Array<EntityId | null | undefined>) => {
    const keys = new Set<string>()
    for (const id of userIds) {
      const key = cacheKey(id ?? '')
      if (!key) continue
      if (authStore.userInfo && sameId(id, authStore.userInfo.id)) {
        nameCache.set(key, resolveSelfName())
        const avatar = resolveSelfAvatar()
        if (avatar) avatarCache.set(key, avatar)
        continue
      }
      if (nameCache.has(key) && avatarCache.has(key)) continue
      keys.add(key)
    }
    if (keys.size === 0) return

    const batchKey = [...keys].sort().join(',')
    const existing = inflight.get(batchKey)
    if (existing) {
      await existing
      return
    }

    const task = (async () => {
      try {
        const res = await getUserPublicProfiles([...keys])
        for (const row of res.data || []) {
          const key = cacheKey(row.userId)
          if (!key) continue
          if (row.nickname?.trim()) {
            nameCache.set(key, row.nickname.trim())
          }
          if (row.avatar?.trim()) {
            avatarCache.set(key, row.avatar.trim())
          }
        }
        for (const key of keys) {
          if (!nameCache.has(key)) {
            nameCache.set(key, fallbackUserLabel(key))
          }
        }
      } catch {
        for (const key of keys) {
          if (!nameCache.has(key)) {
            nameCache.set(key, fallbackUserLabel(key))
          }
        }
      }
    })()

    inflight.set(batchKey, task)
    try {
      await task
    } finally {
      inflight.delete(batchKey)
    }
  }

  const setCachedName = (userId: EntityId, nickname: string) => {
    const key = cacheKey(userId)
    if (key && nickname.trim()) {
      nameCache.set(key, nickname.trim())
    }
  }

  const setCachedAvatar = (userId: EntityId, avatar: string) => {
    const key = cacheKey(userId)
    if (key && avatar.trim()) {
      avatarCache.set(key, avatar.trim())
      if (authStore.userInfo && sameId(userId, authStore.userInfo.id)) {
        authStore.setUserInfo({ ...authStore.userInfo, avatar: avatar.trim() })
      }
    }
  }

  return { displayName, displayAvatar, prefetch, setCachedName, setCachedAvatar }
}
