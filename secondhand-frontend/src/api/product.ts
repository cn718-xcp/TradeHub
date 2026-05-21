import request from '../utils/request'
import type { ApiResponse, PageResult } from '../types/api'
import type { EntityId } from '../types/id'

type VoidResult = ApiResponse<null>

export interface Product {
  id?: EntityId
  sellerId?: EntityId
  categoryId?: number
  title?: string
  description?: string
  price?: number
  originalPrice?: number
  stock?: number
  coverImage?: string
  /** 0-待审核 1-已上架 2-已下架 */
  status?: number
  /** 0-待AI审核 2-待人工复核 3-通过 4-拒绝 */
  auditStatus?: number
  rejectReason?: string
  viewCount?: number
  location?: string
  createTime?: string
  updateTime?: string
  deleted?: number
}

export interface ProductReportDTO {
  productId: EntityId
  /** 1-虚假信息 2-违禁品 3-价格异常 4-侵权 5-其他 */
  reportType: number
  reason: string
  images?: string
}

export interface ProductReport {
  id?: EntityId
  productId?: EntityId
  productTitle?: string
  reporterId?: EntityId
  /** 1-虚假信息 2-违禁品 3-价格异常 4-侵权 5-其他 */
  reportType?: number
  reason?: string
  images?: string
  /** 0-待处理 1-处理中 2-已处理 3-已忽略 */
  status?: number
  handleResult?: string
  handlerId?: EntityId
  handleTime?: string
  createTime?: string
  updateTime?: string
}

/** 审核操作：auditStatus 1-通过 2-驳回 */
export interface ProductAuditDTO {
  productId?: EntityId
  title?: string
  description?: string
  imageUrls?: string[]
  auditStatus?: 1 | 2
  rejectReason?: string
}

export interface Category {
  id?: number
  name?: string
  parentId?: number
  level?: number
  sortOrder?: number
  icon?: string
  /** 0-禁用 1-启用 */
  status?: number
  createTime?: string
  updateTime?: string
  deleted?: number
}

export interface ProductPriceDTO {
  title: string
  coverImage: string
  price: number
  sellerId: EntityId
}

export interface ProductStatisticsVO {
  totalProducts: number
  todayNewProducts: number
  pendingAuditProducts: number
  onSaleProducts: number
  violationProducts: number
  pendingProductReports?: number
}

export const createProduct = (data: Product): Promise<ApiResponse<EntityId>> =>
  request.post('/product', data)

export const updateProduct = (data: Product): Promise<VoidResult> => request.put('/product', data)

export const deleteProduct = (id: EntityId): Promise<VoidResult> => request.delete(`/product/${id}`)

export const getProductDetail = (id: EntityId): Promise<ApiResponse<Product>> =>
  request.get(`/product/${id}`)

/** status：0-待审核 1-已上架 2-已下架，不传查全部 */
export const getMyProducts = (status?: number): Promise<ApiResponse<Product[]>> =>
  request.get('/product/my', { params: status != null ? { status } : {} })

export const getProductList = (params: {
  keyword?: string
  categoryId?: number
}): Promise<ApiResponse<Product[]>> => request.get('/product/list', { params })

export const getProductsByCategory = (categoryId: number): Promise<ApiResponse<Product[]>> =>
  request.get(`/product/category/${categoryId}`)

export const updateProductStatus = (id: EntityId, status: 1 | 2): Promise<VoidResult> =>
  request.put('/product/status', null, { params: { id, status } })

export const reportProduct = (data: ProductReportDTO): Promise<ApiResponse<EntityId>> =>
  request.post('/product/report', data)

export const getProductStatistics = (): Promise<ApiResponse<ProductStatisticsVO>> =>
  request.get('/product/statistics')

export const getCategoryList = (): Promise<ApiResponse<Category[]>> =>
  request.get('/category/list')

export const deductStock = (productId: EntityId, count: number): Promise<ApiResponse<boolean>> =>
  request.post('/product/internal/deductStock', null, { params: { productId, count } })

export const rollbackStock = (productId: EntityId, count: number): Promise<ApiResponse<boolean>> =>
  request.post('/product/internal/rollbackStock', null, { params: { productId, count } })

export const auditProductInternal = (data: ProductAuditDTO): Promise<VoidResult> =>
  request.post('/product/internal/audit', data)

export const getPendingProductsInternal = (
  pageNum: number,
  pageSize: number,
): Promise<ApiResponse<PageResult<Product>>> =>
  request.get('/product/internal/pending-list', { params: { pageNum, pageSize } })

export const getViolationProductsInternal = (
  pageNum: number,
  pageSize: number,
): Promise<ApiResponse<PageResult<Product>>> =>
  request.get('/product/internal/violation-list', { params: { pageNum, pageSize } })

export const getProductPrice = (productId: EntityId): Promise<ApiResponse<ProductPriceDTO>> =>
  request.get('/product/internal/getPrice', { params: { productId } })
