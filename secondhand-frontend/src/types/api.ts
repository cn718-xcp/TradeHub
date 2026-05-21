/** 与后端 com.buka.common.pojo.Result 一致 */

export interface ApiResponse<T> {

  code: number

  msg: string

  data: T

}



/** 后端 Result 业务状态码（与 BusinessException / 全局异常处理一致） */

export const API_RESULT_CODE = {

  SUCCESS: 200,

  BAD_REQUEST: 400,

  UNAUTHORIZED: 401,

  FORBIDDEN: 403,

  NOT_FOUND: 404,

  SERVER_ERROR: 500,

} as const



export type ApiResultCode = (typeof API_RESULT_CODE)[keyof typeof API_RESULT_CODE]



export const isApiResultSuccess = (code: number) => code === API_RESULT_CODE.SUCCESS



export const isApiAuthError = (code: number) => code === API_RESULT_CODE.UNAUTHORIZED



export const isApiForbiddenError = (code: number) => code === API_RESULT_CODE.FORBIDDEN



export const isApiNotFoundError = (code: number) => code === API_RESULT_CODE.NOT_FOUND



export interface PageResult<T> {

  records: T[]

  total: number

  size: number

  current: number

  pages: number

}


