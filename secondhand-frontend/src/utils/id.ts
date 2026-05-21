import type { EntityId } from '../types/id'

const ID_STRING_PATTERN = /^\d{1,20}$/

/** Java Long 最大值（后端 Long 字段上限） */
export const JAVA_LONG_MAX = 9223372036854775807n

/** 是否为后端可反序列化的正整数 Long（用于 @RequestBody 中的 Long 字段） */
export const fitsJavaLong = (value: EntityId | null): boolean => {
  if (!value || !/^\d+$/.test(value)) return false
  try {
    const n = BigInt(value)
    return n > 0n && n <= JAVA_LONG_MAX
  } catch {
    return false
  }
}

/**
 * 将 ID 转为请求体中的 Long 字段值。
 * 自增类 ID 可直接 Number；接近 Long 上限时保持字符串由 Jackson 解析（避免 JS 精度丢失）。
 */
export const toApiLongField = (value: EntityId): number | string => {
  const n = BigInt(value)
  if (n <= BigInt(Number.MAX_SAFE_INTEGER)) {
    return Number(value)
  }
  return value
}

/** 将任意值安全转为 ID 字符串（禁止 Number()，避免精度丢失） */
export const toIdString = (value: unknown): EntityId | null => {
  if (value == null || value === '') return null
  if (typeof value === 'string') {
    const trimmed = value.trim()
    return ID_STRING_PATTERN.test(trimmed) ? trimmed : null
  }
  if (typeof value === 'bigint') {
    const text = String(value)
    return ID_STRING_PATTERN.test(text) ? text : null
  }
  if (typeof value === 'number') {
    if (!Number.isFinite(value) || value <= 0) return null
    return String(value)
  }
  return null
}

/** 从路由 params 解析 ID */
export const parseRouteId = (param: unknown): EntityId | null => {
  const raw = Array.isArray(param) ? param[0] : param
  return toIdString(raw)
}

/** 比较两个 ID 是否相同（兼容 string / number 入参） */
export const sameId = (a: unknown, b: unknown): boolean => {
  const left = toIdString(a)
  const right = toIdString(b)
  return left != null && right != null && left === right
}
