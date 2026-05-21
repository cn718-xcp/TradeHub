import axios, { type AxiosError, type InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import pinia from '../stores'
import { useAuthStore } from '../stores/auth'
import type { ApiResponse } from '../types/api'
import {
  API_RESULT_CODE,
  isApiNotFoundError,
  isApiResultSuccess,
} from '../types/api'
import {
  ApiRequestError,
  shouldTreatAsAuthExpired,
} from './apiError'
import { isJsonLikeString, parseJsonPreservingLongIntegers } from './json'

declare module 'axios' {
  interface AxiosRequestConfig {
    /** 为 true 时不弹出全局错误提示（仍会做 401 登出处理） */
    skipErrorToast?: boolean
    /** 为 true 时 401 不自动跳转登录页（仅清 token / 提示） */
    skipAuthRedirect?: boolean
  }
}

export { ApiRequestError, isApiRequestError, isRequestErrorHandled, getRequestErrorMessage } from './apiError'

const isApiResponse = (payload: unknown): payload is ApiResponse<unknown> =>
  typeof payload === 'object' &&
  payload !== null &&
  'code' in payload &&
  typeof (payload as ApiResponse<unknown>).code === 'number'

const getErrorMessage = (data: unknown, fallback: string) => {
  if (isApiResponse(data)) {
    return data.msg || fallback
  }
  if (typeof data === 'object' && data !== null) {
    const body = data as { msg?: string; message?: string }
    return body.msg || body.message || fallback
  }
  return fallback
}

const getLoginPath = () => (window.location.pathname.startsWith('/admin') ? '/admin/login' : '/login')

const isOnAuthPage = () => {
  const path = window.location.pathname
  return path === '/login' || path === '/admin/login'
}

const AUTH_API_PATHS = [
  '/user/auth/login',
  '/user/auth/register',
  '/user/auth/sendCode',
  '/user/auth/sendResetCode',
  '/user/auth/reset-password',
  '/admin/auth/login',
]

const isAuthApiRequest = (config?: InternalAxiosRequestConfig) => {
  const url = config?.url || ''
  return AUTH_API_PATHS.some((path) => url.includes(path))
}

let handlingAuthError = false

const handleAuthExpired = (message: string, isAdminRequest: boolean, skipRedirect: boolean) => {
  if (handlingAuthError) return
  handlingAuthError = true

  const authStore = useAuthStore(pinia)
  if (isAdminRequest) authStore.clearAdminAuth()
  else authStore.clearUserAuth()

  ElMessage.error(message || '登录已过期，请重新登录')

  const shouldRedirect = !skipRedirect && !isOnAuthPage()
  if (shouldRedirect) {
    window.location.href = getLoginPath()
  }

  window.setTimeout(() => {
    handlingAuthError = false
  }, 1500)
}

const showBusinessErrorToast = (code: number, message: string) => {
  if (isApiNotFoundError(code)) {
    ElMessage.warning(message)
    return
  }
  ElMessage.error(message)
}

const rejectApiError = (code: number, message: string, handled: boolean) =>
  Promise.reject(new ApiRequestError(code, message, handled))

const resolveBusinessFailure = (
  code: number,
  msg: string,
  config: InternalAxiosRequestConfig | undefined,
  isAdminRequest: boolean,
) => {
  const skipToast = config?.skipErrorToast
  const skipRedirect = Boolean(config?.skipAuthRedirect) || isAuthApiRequest(config)

  if (shouldTreatAsAuthExpired(code, msg)) {
    handleAuthExpired(msg, isAdminRequest, skipRedirect)
    return rejectApiError(code, msg, true)
  }

  if (!skipToast && !handlingAuthError) {
    showBusinessErrorToast(code, msg)
  }

  return rejectApiError(code, msg, !skipToast)
}

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  transformResponse: [
    (data: unknown) => {
      if (typeof data !== 'string' || !data.length) return data
      if (!isJsonLikeString(data)) return data
      try {
        return parseJsonPreservingLongIntegers(data)
      } catch {
        return data
      }
    },
  ],
})

service.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore(pinia)
    const token = authStore.getTokenForRequest()

    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    return config
  },
  (error) => Promise.reject(error),
)

service.interceptors.response.use(
  (response) => {
    const payload = response.data
    const isAdminRequest = window.location.pathname.startsWith('/admin')

    // 业务异常：HTTP 200，body 内 code != 200（400/401/403/404/500 等）
    if (isApiResponse(payload) && !isApiResultSuccess(payload.code)) {
      const msg = payload.msg || '请求失败'
      return resolveBusinessFailure(payload.code, msg, response.config, isAdminRequest)
    }

    return payload
  },
  (error: AxiosError) => {
    const status = error.response?.status
    const responseData = error.response?.data
    const config = error.config
    const isAdminRequest = window.location.pathname.startsWith('/admin')

    const businessCode = isApiResponse(responseData)
      ? responseData.code
      : status === 401
        ? API_RESULT_CODE.UNAUTHORIZED
        : undefined

    const message = getErrorMessage(
      responseData,
      status ? `请求失败（${status}）` : error.message || '网络异常，请稍后重试',
    )

    // 网关鉴权失败：HTTP 401，body 通常也带 code=401
    if (status === 401 || (businessCode !== undefined && shouldTreatAsAuthExpired(businessCode, message))) {
      const code = businessCode ?? API_RESULT_CODE.UNAUTHORIZED
      const skipRedirect = Boolean(config?.skipAuthRedirect) || isAuthApiRequest(config)
      handleAuthExpired(message, isAdminRequest, skipRedirect)
      return rejectApiError(code, message, true)
    }

    if (businessCode !== undefined) {
      return resolveBusinessFailure(businessCode, message, config, isAdminRequest)
    }

    const skipToast = config?.skipErrorToast
    if (!skipToast && !handlingAuthError) {
      ElMessage.error(message)
    }

    return rejectApiError(status ?? 0, message, !skipToast)
  },
)

export default service
