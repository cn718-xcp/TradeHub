import {
  API_RESULT_CODE,
  isApiAuthError,
  isApiForbiddenError,
} from '../types/api'

/** 拦截器统一抛出的业务错误，便于页面 catch 时避免重复提示 */
export class ApiRequestError extends Error {
  readonly code: number
  /** 是否已由拦截器展示过提示 */
  readonly handled: boolean

  constructor(code: number, message: string, handled = true) {
    super(message)
    this.name = 'ApiRequestError'
    this.code = code
    this.handled = handled
  }
}

export const isApiRequestError = (error: unknown): error is ApiRequestError =>
  error instanceof ApiRequestError

/** 拦截器已提示过的错误，业务层 catch 时一般无需再 ElMessage */
export const isRequestErrorHandled = (error: unknown) =>
  isApiRequestError(error) && error.handled

export const getRequestErrorMessage = (error: unknown, fallback = '请求失败') => {
  if (isApiRequestError(error)) return error.message
  if (error instanceof Error && error.message) return error.message
  return fallback
}

export const getRequestErrorCode = (error: unknown): number | undefined => {
  if (isApiRequestError(error)) return error.code
  return undefined
}

const TOKEN_INVALID_PATTERNS = [
  /token/i,
  /未能读取到有效/i,
  /未登录|未登陆/,
  /登录已过期|登录失效|登录状态/i,
  /请先登录/,
  /无效.*凭证/,
]

export const isTokenInvalidMessage = (message: string) =>
  TOKEN_INVALID_PATTERNS.some((pattern) => pattern.test(message))

/**
 * 判定是否应按未登录/Token 失效处理（清 token、跳转登录）。
 * 403 权限不足不走登出流程。
 */
export const shouldTreatAsAuthExpired = (code: number, message: string) => {
  if (isApiForbiddenError(code)) return false
  if (isApiAuthError(code)) return true
  if (code === API_RESULT_CODE.BAD_REQUEST || code === API_RESULT_CODE.NOT_FOUND) {
    return false
  }
  return isTokenInvalidMessage(message)
}
