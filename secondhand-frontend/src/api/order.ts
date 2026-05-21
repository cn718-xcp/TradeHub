import request from '../utils/request'
import type { ApiResponse, PageResult } from '../types/api'
import type { EntityId } from '../types/id'

type VoidResult = ApiResponse<null>

export interface Order {
  id: EntityId
  orderNo: string
  buyerId: EntityId
  sellerId: EntityId
  productId: EntityId
  productName: string
  productImage: string
  price: number
  alipayTradeNo: string
  /** 0-待支付 1-待发货 2-已发货 3-已完成 4-已取消 5-售后中 */
  status: number
  payTime: string
  deliveryTime: string
  logisticsNo: string
  logisticsCompany: string
  finishTime: string
  cancelTime: string
  createTime: string
  updateTime: string
}

export interface LogisticsTrack {
  id: EntityId
  orderNo: string
  logisticsNo: string
  logisticsCompany: string
  trackInfo: string
  latestStatus: string
  latestLocation: string
  latestTime: string
  createTime: string
  updateTime: string
}

export interface LogisticsInputDTO {
  logisticsNo: string
  logisticsCompany: string
}

export interface AfterSale {
  id: EntityId
  orderNo: string
  buyerId: EntityId
  sellerId: EntityId
  productId: EntityId
  productName: string
  productImage: string
  orderPrice: number
  refundAmount: number
  type: number
  reason: string
  description: string
  evidenceImages: string
  status: number
  rejectReason: string
  arbitrateStatus: number
  arbitrateResult: number
  arbitrateReason: string
  arbitratorId: EntityId
  arbitrateTime: string
  returnLogisticsNo: string
  returnLogisticsCompany: string
  handleTime: string
  refundTime: string
  createTime: string
  updateTime: string
}

export interface AfterSaleApplyDTO {
  orderNo: string
  type: number
  refundAmount: number
  reason: string
  description?: string
  evidenceImages?: string
}

export interface SellerProcessAfterSaleDTO {
  processResult: 1 | 2
  rejectReason?: string
}

export interface OrderStatisticsVO {
  totalOrders: number
  todayOrders: number
  totalTransactionAmount: number
  todayTransactionAmount: number
  pendingPaymentOrders: number
  pendingDeliveryOrders: number
  completedOrders: number
  pendingArbitrationAfterSales?: number
}

export const createOrder = (productId: EntityId): Promise<ApiResponse<string>> =>
  request.post('/order/create', null, { params: { productId } })

export const cancelOrder = (orderNo: string): Promise<VoidResult> =>
  request.post('/order/cancel', null, { params: { orderNo } })

export const mockPayOrder = (orderNo: string): Promise<VoidResult> =>
  request.post('/order/pay', null, { params: { orderNo } })

export const getOrderDetail = (orderNo: string): Promise<ApiResponse<Order>> =>
  request.get(`/order/${orderNo}`)

export const getOrderList = (params: {
  pageNum?: number
  pageSize?: number
  status?: number
}): Promise<ApiResponse<PageResult<Order>>> => request.get('/order/list', { params })

/** 我卖出的订单（卖家视角） */
export const getSellerOrderList = (params: {
  pageNum?: number
  pageSize?: number
  status?: number
}): Promise<ApiResponse<PageResult<Order>>> => request.get('/order/seller/list', { params })

export const getTop5Orders = (): Promise<ApiResponse<unknown[]>> => request.get('/order/top5')

export const deliverOrder = (orderNo: string): Promise<VoidResult> =>
  request.put(`/order/deliver/${orderNo}`)

export const confirmOrder = (orderNo: string): Promise<VoidResult> =>
  request.put(`/order/confirm/${orderNo}`)

export const inputLogistics = (orderNo: string, data: LogisticsInputDTO): Promise<VoidResult> =>
  request.put(`/order/logistics/${orderNo}`, data)

export const getLogisticsTrack = (orderNo: string): Promise<ApiResponse<LogisticsTrack>> =>
  request.get(`/order/logistics/${orderNo}`, { skipErrorToast: true })

export const applyAfterSale = (data: AfterSaleApplyDTO): Promise<ApiResponse<EntityId>> =>
  request.post('/order/aftersale/apply', data)

export const getAfterSaleDetail = (id: EntityId): Promise<ApiResponse<AfterSale>> =>
  request.get(`/order/aftersale/${id}`)

/** 按订单号查询售后（买家/卖家） */
export const getAfterSaleByOrderNo = (orderNo: string): Promise<ApiResponse<AfterSale>> =>
  request.get(`/order/aftersale/by-order/${orderNo}`)

export const processAfterSaleBySeller = (
  id: EntityId,
  data: SellerProcessAfterSaleDTO,
): Promise<VoidResult> => request.put(`/order/aftersale/process/${id}`, data)

export const createAlipayLink = (orderNo: string): Promise<ApiResponse<string>> =>
  request.post('/order/pay/alipay', null, { params: { orderNo } })

export const getOrderStatistics = (): Promise<ApiResponse<OrderStatisticsVO>> =>
  request.get('/order/statistics')
