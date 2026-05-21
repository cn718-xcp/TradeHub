/** 订单状态（Order.status） */
export const ORDER_STATUS = {
  PENDING_PAY: 0,
  PAID_PENDING_DELIVERY: 1,
  DELIVERED: 2,
  COMPLETED: 3,
  CANCELLED: 4,
  AFTER_SALE: 5,
} as const

export const ORDER_STATUS_LABEL: Record<number, string> = {
  [ORDER_STATUS.PENDING_PAY]: '待支付',
  [ORDER_STATUS.PAID_PENDING_DELIVERY]: '待发货',
  [ORDER_STATUS.DELIVERED]: '已发货',
  [ORDER_STATUS.COMPLETED]: '已完成',
  [ORDER_STATUS.CANCELLED]: '已取消',
  [ORDER_STATUS.AFTER_SALE]: '售后中',
}

/** 售后类型（AfterSaleApplyDTO.type） */
export const AFTER_SALE_TYPE = {
  REFUND_ONLY: 1,
  RETURN_REFUND: 2,
} as const

/** 售后状态（AfterSale.status） */
export const AFTER_SALE_STATUS_LABEL: Record<number, string> = {
  0: '待处理',
  1: '商家同意',
  2: '商家拒绝',
  3: '买家已退货',
  4: '退款成功',
  5: '退款失败',
  6: '已取消',
}

/** 卖家处理售后 processResult */
export const SELLER_AFTER_SALE_RESULT = {
  AGREE: 1,
  REJECT: 2,
} as const

/** 仲裁状态（AfterSale.arbitrateStatus） */
export const ARBITRATE_STATUS_LABEL: Record<number, string> = {
  0: '无需仲裁',
  1: '待仲裁',
  2: '仲裁中',
  3: '仲裁完成',
}

/** 售后类型文案 */
export const AFTER_SALE_TYPE_LABEL: Record<number, string> = {
  [AFTER_SALE_TYPE.REFUND_ONLY]: '仅退款',
  [AFTER_SALE_TYPE.RETURN_REFUND]: '退货退款',
}

/** 管理员仲裁结果 */
export const ARBITRATE_RESULT = {
  SUPPORT_BUYER: 1,
  SUPPORT_SELLER: 2,
} as const

export const ARBITRATE_RESULT_LABEL: Record<number, string> = {
  [ARBITRATE_RESULT.SUPPORT_BUYER]: '支持买家',
  [ARBITRATE_RESULT.SUPPORT_SELLER]: '支持卖家',
}

export const orderStatusLabel = (status?: number) =>
  status != null ? ORDER_STATUS_LABEL[status] ?? `状态${status}` : '-'
