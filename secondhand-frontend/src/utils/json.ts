/** 将 JSON 中 16 位及以上的整数在解析前改为字符串，避免 Number 精度丢失 */
const LONG_INT_JSON_PATTERN = /([:\[,]\s*)(-?\d{16,})(?=\s*[,\}\]])/g

export const parseJsonPreservingLongIntegers = (jsonString: string): unknown =>
  JSON.parse(jsonString.replace(LONG_INT_JSON_PATTERN, '$1"$2"'))

export const isJsonLikeString = (data: string): boolean => {
  const trimmed = data.trim()
  return trimmed.startsWith('{') || trimmed.startsWith('[')
}
