/** 将后端返回的图片路径转为可在 img / el-avatar 中使用的地址 */
export const resolveMediaUrl = (url?: string | null): string | undefined => {
  const trimmed = url?.trim()
  if (!trimmed) return undefined
  if (/^https?:\/\//i.test(trimmed) || trimmed.startsWith('data:') || trimmed.startsWith('blob:')) {
    return trimmed
  }
  if (trimmed.startsWith('/')) return trimmed
  return `/${trimmed.replace(/^\/+/, '')}`
}
