import type { UserInfo } from '../stores/auth'
import type { EntityId } from '../types/id'
import { parseJsonPreservingLongIntegers } from './json'
import { toIdString } from './id'

export interface ParsedUserProfile {
  id: EntityId
  username: string
  role: 'user'
  nickname?: string
  avatar?: string
  introduction?: string
}

const pickString = (obj: Record<string, unknown>, keys: string[], fallback = '') => {
  for (const key of keys) {
    const value = obj[key]
    if (typeof value === 'string' && value.trim()) return value.trim()
  }
  return fallback
}

const pickId = (obj: Record<string, unknown>, keys: string[]): EntityId | undefined => {
  for (const key of keys) {
    const id = toIdString(obj[key])
    if (id) return id
  }
  return undefined
}

/** 将后端 userInfo 接口返回值（ResultString.data）解析为前端用户信息 */
export const parseUserInfoFromApi = (
  data: unknown,
  fallback: { phone?: string; username?: string } = {},
): ParsedUserProfile => {
  const defaultUsername = fallback.username || fallback.phone || '用户'

  if (typeof data === 'string') {
    const trimmed = data.trim()
    if (!trimmed) {
      return { id: '0', username: defaultUsername, role: 'user' }
    }
    try {
      const parsed = parseJsonPreservingLongIntegers(trimmed) as unknown
      if (parsed && typeof parsed === 'object') {
        return parseUserInfoFromApi(parsed, fallback)
      }
    } catch {
      // 旧版 userInfo 接口仅返回「当前登录用户ID:x」等描述文本，不能当作昵称/简介
      if (/当前登录用户\s*ID\s*[:：]?\s*\d+/i.test(trimmed)) {
        const idMatch = trimmed.match(/(\d+)\s*$/)
        return {
          id: idMatch ? idMatch[1] : '0',
          username: defaultUsername,
          role: 'user',
        }
      }
      return { id: '0', username: trimmed, role: 'user' }
    }
  }

  if (data && typeof data === 'object') {
    const obj = data as Record<string, unknown>
    const nested =
      obj.userInfo && typeof obj.userInfo === 'object'
        ? (obj.userInfo as Record<string, unknown>)
        : obj

    // 账号 ID 必须用 userId；id 多为 user_info 表主键，不能当作登录用户 ID
    const id =
      pickId(nested, ['userId']) ??
      pickId(obj, ['userId']) ??
      pickId(nested, ['id']) ??
      pickId(obj, ['id']) ??
      '0'
    const nickname = pickString(nested, ['nickname']) || pickString(obj, ['nickname'])
    const username =
      nickname ||
      pickString(nested, ['username', 'phone']) ||
      pickString(obj, ['username', 'phone']) ||
      defaultUsername

    return {
      id,
      username,
      role: 'user',
      nickname: nickname || undefined,
      avatar: pickString(nested, ['avatar']) || pickString(obj, ['avatar']) || undefined,
      introduction:
        pickString(nested, ['introduction']) || pickString(obj, ['introduction']) || undefined,
    }
  }

  return { id: '0', username: defaultUsername, role: 'user' }
}

/** 写入 Pinia 的精简用户信息 */
export const toAuthUserInfo = (profile: ParsedUserProfile): UserInfo => ({
  id: profile.id,
  username: profile.username,
  nickname: profile.nickname,
  avatar: profile.avatar,
  role: 'user',
})

/** 无昵称时的占位展示（与后端默认「用户{id}」一致） */
export const fallbackUserLabel = (userId: EntityId | null | undefined) => {
  const id = toIdString(userId)
  return id ? `用户${id}` : '用户'
}
