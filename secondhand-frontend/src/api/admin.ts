import request from '../utils/request'
import type { ApiResponse, PageResult } from '../types/api'
import type { EntityId } from '../types/id'
import type { Category, Product, ProductAuditDTO, ProductReport, ProductStatisticsVO } from './product'
import type { ReviewReport } from './interaction'
import type { AfterSale, Order, OrderStatisticsVO } from './order'

type VoidResult = ApiResponse<null>

export interface AdminLoginDTO {
  username: string
  password: string
}

export interface UserAccount {
  id: EntityId
  phone: string
  password: string
  status: number
  createTime: string
  updateTime: string
}

export interface UserInfo {
  id: EntityId
  userId: EntityId
  nickname: string
  avatar: string
  realName: string
  idCard: string
  creditScore: number
  introduction: string
  createTime: string
  updateTime: string
}

export interface UserDetailVO {
  userAccount: UserAccount
  userInfo: UserInfo
}

export interface AdminUpdateUserDTO {
  nickname?: string
  avatar?: string
  introduction?: string
  realName?: string
  idCard?: string
  creditScore?: number
}

export interface UserStatisticsVO {
  totalUsers: number
  todayNewUsers: number
  activeUsers: number
  bannedUsers: number
}

export interface StatisticsTrendVO {
  dates: string[]
  newUsers: number[]
  newProducts: number[]
  newOrders: number[]
  transactionAmounts: number[]
}

export interface AdminArbitrateAfterSaleDTO {
  /** 售后主键（库表自增 Long），勿传商品/订单等超长雪花 ID */
  afterSaleId: number
  /** 1-支持买家 2-支持卖家 */
  arbitrateResult: 1 | 2
  arbitrateReason: string
}

const extractPageRecords = <T>(data: unknown): T[] => {
  if (Array.isArray(data)) return data as T[]
  if (data && typeof data === 'object' && Array.isArray((data as { records?: T[] }).records)) {
    return (data as { records: T[] }).records
  }
  return []
}

export const adminLogin = (data: AdminLoginDTO): Promise<ApiResponse<string>> =>
  request.post('/admin/auth/login', data)

export const adminLogout = (): Promise<VoidResult> => request.post('/admin/auth/logout')

export const getUserListByAdmin = (params: {
  pageNum?: number
  pageSize?: number
  phone?: string
  status?: number
}): Promise<ApiResponse<PageResult<UserAccount>>> => request.get('/admin/user/list', { params })

export const getUserDetailByAdmin = (id: EntityId): Promise<ApiResponse<UserDetailVO>> =>
  request.get(`/admin/user/${id}`)

export const updateUserByAdmin = (id: EntityId, data: AdminUpdateUserDTO): Promise<VoidResult> =>
  request.put(`/admin/user/${id}`, data)

export const banUserByAdmin = (id: EntityId): Promise<VoidResult> => request.post(`/admin/user/ban/${id}`)

export const unbanUserByAdmin = (id: EntityId): Promise<VoidResult> =>
  request.post(`/admin/user/unban/${id}`)

export const getUserStatisticsByAdmin = (): Promise<ApiResponse<UserStatisticsVO>> =>
  request.get('/admin/statistics/user')

export const getProductStatisticsByAdmin = (): Promise<ApiResponse<ProductStatisticsVO>> =>
  request.get('/admin/statistics/product')

export const getOrderStatisticsByAdmin = (): Promise<ApiResponse<OrderStatisticsVO>> =>
  request.get('/admin/statistics/order')

export const getStatisticsTrendByAdmin = (
  days = 7,
): Promise<ApiResponse<StatisticsTrendVO>> =>
  request.get('/admin/statistics/trend', { params: { days } })

/** 全平台订单列表（管理端） */
export const getOrderListByAdmin = (params: {
  pageNum?: number
  pageSize?: number
  status?: number
}): Promise<ApiResponse<PageResult<Order>>> => request.get('/admin/order/list', { params })

/** 订单详情（管理端，无买卖家权限限制） */
export const getOrderDetailByAdmin = (orderNo: string): Promise<ApiResponse<Order>> =>
  request.get(`/admin/order/${orderNo}`)

/** 管理端分类 CRUD（admin 服务 OpenAPI） */
export const addCategoryByAdmin = (data: Category): Promise<ApiResponse<number>> =>
  request.post('/admin/category', data)

export const updateCategoryByAdmin = (id: number, data: Category): Promise<VoidResult> =>
  request.put(`/admin/category/${id}`, data)

export const deleteCategoryByAdmin = (id: number): Promise<VoidResult> =>
  request.delete(`/admin/category/${id}`)

export const auditProductByAdmin = (data: ProductAuditDTO): Promise<VoidResult> =>
  request.post('/admin/audit/product', data)

export const getPendingProductsByAdmin = (params?: {
  pageNum?: number
  pageSize?: number
  /** 2-待人工 3-通过 4-拒绝，默认 2 */
  auditStatus?: number
}): Promise<ApiResponse<PageResult<Product> | Product[]>> =>
  request.get('/admin/audit/pending-list', { params })

export const getViolationProductsByAdmin = (params?: {
  pageNum?: number
  pageSize?: number
}): Promise<ApiResponse<PageResult<Product> | Product[]>> =>
  request.get('/admin/product/violation-list', { params })

/** 待处理商品举报列表 */
export const getPendingProductReportsByAdmin = (params?: {
  pageNum?: number
  pageSize?: number
}): Promise<ApiResponse<ProductReport[]>> =>
  request.get('/admin/product/report-list', { params })

export const auditProductReportByAdmin = (data: ProductReport): Promise<ApiResponse<string>> =>
  request.post('/admin/product/report/audit', data)

export const extractAdminProductRecords = extractPageRecords<Product>

export const auditReviewByAdmin = (data: ReviewReport): Promise<ApiResponse<string>> =>
  request.post('/admin/review/audit', data)

export const getViolationReviewsByAdmin = (params?: {
  pageNum?: number
  pageSize?: number
}): Promise<ApiResponse<ReviewReport[]>> => request.get('/admin/review/violation-list', { params })

/** 待仲裁售后列表 */
export const getPendingArbitrationAfterSalesByAdmin = (params?: {
  pageNum?: number
  pageSize?: number
}): Promise<ApiResponse<PageResult<AfterSale>>> =>
  request.get('/admin/aftersale/pending-list', { params })

/** 售后详情（管理端） */
export const getAfterSaleDetailByAdmin = (id: EntityId): Promise<ApiResponse<AfterSale>> =>
  request.get(`/admin/aftersale/${id}`)

export const arbitrateAfterSaleByAdmin = (data: AdminArbitrateAfterSaleDTO): Promise<VoidResult> =>
  request.post('/admin/aftersale/arbitrate', data)
