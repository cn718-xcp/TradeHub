import request from '../utils/request'
import type { ApiResponse } from '../types/api'
import type { EntityId } from '../types/id'

/** 登录类型：1-验证码登录 2-密码登录 */
export type LoginType = 1 | 2

export interface LoginDTO {
  phone?: string
  code?: string
  password?: string
  loginType?: LoginType
}

export interface RegisterDTO {
  phone?: string
  code?: string
  password?: string
  nickname?: string
}

export interface ResetPasswordDTO {
  phone: string
  code: string
  newPassword: string
}

export interface ChangePasswordDTO {
  oldPassword: string
  newPassword: string
}

export interface UpdateUserInfoDTO {
  nickname?: string
  avatar?: string
  introduction?: string
}

/** 与后端 UserInfo 实体一致 */
export interface UserProfileInfo {
  id?: EntityId
  userId: EntityId
  nickname: string
  avatar?: string
  introduction?: string
  creditScore?: number
  realName?: string
  idCard?: string
  createTime?: string
  updateTime?: string
}

export interface UserAddress {
  id: EntityId
  userId: EntityId
  receiverName: string
  receiverPhone: string
  province: string
  city: string
  district: string
  detailAddress: string
  isDefault: number
  createTime: string
  updateTime: string
  deleted: number
}

export interface AddressDTO {
  receiverName: string
  receiverPhone: string
  province: string
  city: string
  district: string
  detailAddress: string
  /** 0-否 1-是 */
  isDefault?: number
}

export type UpdateAddressDTO = AddressDTO

type VoidResult = ApiResponse<null>

export const userLogin = (data: LoginDTO): Promise<ApiResponse<string>> =>
  request.post('/user/auth/login', data)

export const userRegister = (data: RegisterDTO): Promise<VoidResult> =>
  request.post('/user/auth/register', data)

export const userLogout = (): Promise<VoidResult> => request.post('/user/auth/logout')

export const sendLoginCode = (phone: string): Promise<VoidResult> =>
  request.post('/user/auth/sendCode', null, { params: { phone } })

export const sendResetCode = (phone: string): Promise<VoidResult> =>
  request.post('/user/auth/sendResetCode', null, { params: { phone } })

export const resetPassword = (data: ResetPasswordDTO): Promise<VoidResult> =>
  request.post('/user/auth/reset-password', data)

export const changePassword = (data: ChangePasswordDTO): Promise<VoidResult> =>
  request.put('/user/auth/password', data)

export const updateUserInfo = (data: UpdateUserInfoDTO): Promise<VoidResult> =>
  request.put('/user/auth/info', data)

/** 获取当前登录用户的扩展资料（昵称、简介等） */
export const getCurrentUserInfo = (): Promise<ApiResponse<UserProfileInfo>> =>
  request.get('/user/auth/detail')

export interface UserPublicProfile {
  userId: EntityId
  nickname: string
  avatar?: string
}

/** 批量获取用户公开昵称（评价、私信等展示） */
export const getUserPublicProfiles = (
  userIds: EntityId[],
): Promise<ApiResponse<UserPublicProfile[]>> =>
  request.post('/user/profile/batch', userIds)

export const addAddress = (data: AddressDTO): Promise<VoidResult> =>
  request.post('/user/address', data)

export const updateAddress = (id: EntityId, data: UpdateAddressDTO): Promise<VoidResult> =>
  request.put(`/user/address/${id}`, data)

export const deleteAddress = (id: EntityId): Promise<VoidResult> =>
  request.delete(`/user/address/${id}`)

export const setDefaultAddress = (id: EntityId): Promise<VoidResult> =>
  request.put(`/user/address/default/${id}`)

export const getAddressList = (): Promise<ApiResponse<UserAddress[]>> =>
  request.get('/user/address/list')
