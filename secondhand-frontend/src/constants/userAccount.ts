/** 用户账号状态（与后端 UserAccount.status 约定：1=正常，0=封禁） */
export const USER_ACCOUNT_STATUS = {
  BANNED: 0,
  NORMAL: 1,
} as const

export const isUserAccountNormal = (status: number) => status === USER_ACCOUNT_STATUS.NORMAL

export const isUserAccountBanned = (status: number) => status === USER_ACCOUNT_STATUS.BANNED
