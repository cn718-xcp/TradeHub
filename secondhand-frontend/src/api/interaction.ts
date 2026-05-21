import request from '../utils/request'
import type { ApiResponse } from '../types/api'
import type { EntityId } from '../types/id'
import { toIdString } from '../utils/id'

export interface Review {
  id?: string
  productId?: EntityId
  userId?: EntityId
  orderId?: EntityId
  productScore?: number
  serviceScore?: number
  logisticsScore?: number
  content?: string
  images?: string[]
  parentId?: string
  createTime?: string
}

export interface ReviewReport {
  id?: EntityId
  reviewId?: string
  reporterId?: EntityId
  /** 1-低俗色情 2-人身攻击 3-虚假信息 4-其他 */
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

export interface Favorite {
  id: EntityId
  userId: EntityId
  productId: EntityId
  createTime: string
}

export interface Notification {
  id: EntityId
  userId: EntityId
  /** REVIEW | FAVORITE | CONSULT | ORDER */
  type: string
  relatedId: EntityId
  content: string
  /** 0-未读 1-已读 */
  isRead: number
  createTime: string
}

export interface ChatMessage {
  id?: string
  sessionId?: EntityId
  senderId?: EntityId
  receiverId?: EntityId
  content?: string
  type?: 'TEXT' | 'IMAGE'
  createTime?: string
}

export interface ChatSession {
  id: EntityId
  user1Id: EntityId
  user2Id: EntityId
  lastMessage: string
  lastMessageTime: string
  createTime: string
  updateTime: string
}

type ReviewRaw = Review & {
  parent_id?: string
  user_id?: EntityId
  product_id?: EntityId
  order_id?: EntityId
}

const normalizeParentId = (value: unknown): string | undefined => {
  if (value == null || value === '' || value === 0 || value === '0') return undefined
  return toIdString(value) ?? (typeof value === 'string' ? value : undefined)
}

/** 统一评价 ID 字段，便于主评/回复分组 */
export const normalizeReview = (raw: ReviewRaw): Review => ({
  ...raw,
  id: toIdString(raw.id) ?? raw.id,
  parentId: normalizeParentId(raw.parentId ?? raw.parent_id),
  userId: toIdString(raw.userId ?? raw.user_id) ?? raw.userId,
  productId: toIdString(raw.productId ?? raw.product_id) ?? raw.productId,
  orderId: toIdString(raw.orderId ?? raw.order_id) ?? raw.orderId,
})

export const publishReview = (data: Review): Promise<ApiResponse<string>> =>
  request.post('/interaction/review/publish', data)

export const replyReview = (data: Review): Promise<ApiResponse<string>> =>
  request.post('/interaction/review/reply', data)

export const deleteReview = (id: string): Promise<ApiResponse<string>> =>
  request.delete(`/interaction/review/${id}`)

export const getReviewList = async (productId: EntityId): Promise<ApiResponse<Review[]>> => {
  const res = (await request.get(`/interaction/review/list/${productId}`)) as ApiResponse<ReviewRaw[]>
  const list = res.data
  if (Array.isArray(list)) {
    res.data = list.map(normalizeReview)
  }
  return res as ApiResponse<Review[]>
}

export const reportReview = (data: ReviewReport): Promise<ApiResponse<string>> =>
  request.post('/interaction/review/report', data)

export const addFavorite = (productId: EntityId): Promise<ApiResponse<string>> =>
  request.post(`/interaction/favorite/add/${productId}`)

export const addFavoriteGet = (productId: EntityId): Promise<ApiResponse<string>> =>
  request.get(`/interaction/favorite/add/${productId}`)

export const removeFavorite = (productId: EntityId): Promise<ApiResponse<string>> =>
  request.post(`/interaction/favorite/remove/${productId}`)

export const getFavoriteList = (): Promise<ApiResponse<Favorite[]>> =>
  request.get('/interaction/favorite/list')

export const sendChatMessage = (data: ChatMessage): Promise<ApiResponse<string>> =>
  request.post('/interaction/chat/send', data)

export const getChatSessions = (): Promise<ApiResponse<ChatSession[]>> =>
  request.get('/interaction/chat/list')

export const getChatHistory = (sessionId: EntityId): Promise<ApiResponse<ChatMessage[]>> =>
  request.get(`/interaction/chat/${sessionId}`)

export const getNotificationList = (): Promise<ApiResponse<Notification[]>> =>
  request.get('/interaction/notification/list')

export const markNotificationRead = (id: EntityId): Promise<ApiResponse<string>> =>
  request.put(`/interaction/notification/read/${id}`)

