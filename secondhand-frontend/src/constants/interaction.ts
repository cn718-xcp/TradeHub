/** 通知是否已读 */
export const NOTIFICATION_READ = {
  UNREAD: 0,
  READ: 1,
} as const

/** 通知类型 */
export const NOTIFICATION_TYPE_LABEL: Record<string, string> = {
  REVIEW: '评价',
  FAVORITE: '收藏',
  CONSULT: '咨询',
  ORDER: '订单',
}

/** 评价举报处理状态 */
export const REVIEW_REPORT_STATUS = {
  PENDING: 0,
  PROCESSING: 1,
  HANDLED: 2,
  IGNORED: 3,
} as const

/** 评价举报类型 */
export const REVIEW_REPORT_TYPE = {
  VULGAR: 1,
  ATTACK: 2,
  FAKE: 3,
  OTHER: 4,
} as const

export const REVIEW_REPORT_TYPE_OPTIONS = [
  { label: '低俗色情', value: REVIEW_REPORT_TYPE.VULGAR },
  { label: '人身攻击', value: REVIEW_REPORT_TYPE.ATTACK },
  { label: '虚假信息', value: REVIEW_REPORT_TYPE.FAKE },
  { label: '其他', value: REVIEW_REPORT_TYPE.OTHER },
]

export const reviewReportTypeLabel = (type?: number) =>
  REVIEW_REPORT_TYPE_OPTIONS.find((item) => item.value === type)?.label ?? '未知'

/** 聊天消息类型 */
export const CHAT_MESSAGE_TYPE = {
  TEXT: 'TEXT',
  IMAGE: 'IMAGE',
} as const

export const notificationTypeLabel = (type?: string) =>
  type ? NOTIFICATION_TYPE_LABEL[type] || type : '系统'
