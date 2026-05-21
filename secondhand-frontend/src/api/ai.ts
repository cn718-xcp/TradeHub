import request from '../utils/request'
import type { ApiResponse } from '../types/api'
import type { ProductAuditDTO } from './product'

export interface PricingSuggestRequest {
  title: string
  description?: string
  categoryId?: number
  categoryName?: string
  originalPrice?: number
  condition?: string
  location?: string
  expectedPrice?: number
}

export interface PricingSuggestResponse {
  suggestedPrice: number
  minPrice: number
  maxPrice: number
  reasoning: string
  marketDemand: number
  quickSalePrice: number
}

export interface ContentGenerateRequest {
  title: string
  categoryName?: string
  keyFeatures: string
  condition?: string
  purchaseTime?: string
  usageDescription?: string
  defects?: string
  accessories?: string
  sellReason?: string
  style?: number
}

export interface ContentGenerateResponse {
  optimizedTitle: string
  description: string
  tags: string
  styleDescription: string
}

const AI_REQUEST_TIMEOUT = 60000

export const getAiPricingSuggest = (data: PricingSuggestRequest): Promise<ApiResponse<PricingSuggestResponse>> =>
  request.post('/ai/pricing/suggest', data, { timeout: AI_REQUEST_TIMEOUT })

export const getAiContentGenerate = (data: ContentGenerateRequest): Promise<ApiResponse<ContentGenerateResponse>> =>
  request.post('/ai/content/generate', data, { timeout: AI_REQUEST_TIMEOUT })

/** AI 审核测试（开发调试用） */
export const testAudit = (data: ProductAuditDTO): Promise<ApiResponse<string>> =>
  request.post('/test/audit', data, { timeout: AI_REQUEST_TIMEOUT })
