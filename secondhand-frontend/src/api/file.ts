import request from '../utils/request'
import type { ApiResponse } from '../types/api'

type VoidResult = ApiResponse<null>

export interface FileUploadVO {
  url: string
  originalName: string
}

/** 单文件上传（multipart/form-data，字段名 file） */
export const uploadFile = (file: File): Promise<ApiResponse<FileUploadVO>> => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/upload', formData)
}

/** 批量上传（multipart/form-data，字段名 files） */
export const batchUploadFile = (files: File[]): Promise<ApiResponse<FileUploadVO[]>> => {
  const formData = new FormData()
  files.forEach((file) => formData.append('files', file))
  return request.post('/file/batch-upload', formData)
}

/** 按 URL 删除文件 */
export const deleteFileByUrl = (url: string): Promise<VoidResult> =>
  request.delete('/file', { params: { url } })
