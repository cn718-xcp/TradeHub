/** 商品上架状态（Product.status） */

export const PRODUCT_STATUS = {

  PENDING: 0,

  ON_SALE: 1,

  OFF_SALE: 2,

} as const



/** 商品审核状态（Product.auditStatus） */

export const PRODUCT_AUDIT_STATUS = {

  PENDING_AI: 0,

  PENDING_MANUAL: 2,

  PASS: 3,

  REJECT: 4,

} as const



/** 审核操作 DTO（ProductAuditDTO.auditStatus） */

export const PRODUCT_AUDIT_ACTION = {

  PASS: 1,

  REJECT: 2,

} as const



/** 上架/下架操作参数（updateProductStatus） */

export const PRODUCT_SHELF_STATUS = {

  ON_SALE: 1,

  OFF_SALE: 2,

} as const



export const PRODUCT_STATUS_LABEL: Record<number, string> = {

  [PRODUCT_STATUS.PENDING]: '待审核',

  [PRODUCT_STATUS.ON_SALE]: '已上架',

  [PRODUCT_STATUS.OFF_SALE]: '已下架',

}



export const PRODUCT_AUDIT_STATUS_LABEL: Record<number, string> = {

  [PRODUCT_AUDIT_STATUS.PENDING_AI]: 'AI审核中',

  [PRODUCT_AUDIT_STATUS.PENDING_MANUAL]: '待人工复核',

  [PRODUCT_AUDIT_STATUS.PASS]: '审核通过',

  [PRODUCT_AUDIT_STATUS.REJECT]: '审核拒绝',

  1: '审核通过', // 历史 AI 通过写入值

}



/** AI 审核中（不可上架） */

export const isProductAuditPendingAi = (auditStatus?: number) =>

  auditStatus === PRODUCT_AUDIT_STATUS.PENDING_AI



/** 待管理员人工复核 */

export const isProductAuditPendingManual = (auditStatus?: number, shelfStatus?: number) =>

  auditStatus === PRODUCT_AUDIT_STATUS.PENDING_MANUAL &&

  (shelfStatus == null || shelfStatus === PRODUCT_STATUS.PENDING)



/** 审核流程未结束（AI 中或待人工） */

export const isProductAuditPending = (auditStatus?: number, shelfStatus?: number) =>

  isProductAuditPendingAi(auditStatus) || isProductAuditPendingManual(auditStatus, shelfStatus)



/** 是否终局驳回（含历史：auditStatus=2 且已下架） */

export const isProductAuditRejected = (

  auditStatus?: number,

  shelfStatus?: number,

) => {

  if (auditStatus === PRODUCT_AUDIT_STATUS.REJECT) return true

  return (

    auditStatus === PRODUCT_AUDIT_STATUS.PENDING_MANUAL &&

    shelfStatus === PRODUCT_STATUS.OFF_SALE

  )

}



/** 是否可直接上架（已通过审核，含历史 auditStatus=1） */

export const canProductDirectRelist = (auditStatus?: number) =>

  auditStatus === PRODUCT_AUDIT_STATUS.PASS || auditStatus === 1



export const PRODUCT_REPORT_TYPE = {

  FAKE: 1,

  PROHIBITED: 2,

  PRICE: 3,

  INFRINGEMENT: 4,

  OTHER: 5,

} as const



export const PRODUCT_REPORT_TYPE_OPTIONS = [

  { label: '虚假信息', value: PRODUCT_REPORT_TYPE.FAKE },

  { label: '违禁品', value: PRODUCT_REPORT_TYPE.PROHIBITED },

  { label: '价格异常', value: PRODUCT_REPORT_TYPE.PRICE },

  { label: '侵权', value: PRODUCT_REPORT_TYPE.INFRINGEMENT },

  { label: '其他', value: PRODUCT_REPORT_TYPE.OTHER },

]

/** 商品举报处理状态 */
export const PRODUCT_REPORT_STATUS = {
  PENDING: 0,
  PROCESSING: 1,
  HANDLED: 2,
  IGNORED: 3,
} as const

export const productReportTypeLabel = (type?: number) =>
  PRODUCT_REPORT_TYPE_OPTIONS.find((item) => item.value === type)?.label ?? '未知'

