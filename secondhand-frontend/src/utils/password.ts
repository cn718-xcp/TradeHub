import { md5 } from 'js-md5'

/**
 * 密码登录、校验旧密码：前端传 MD5(明文)，与库中 md5(明文) 直接比对。
 * 后端 AuthService.login / changePassword 旧密码校验走此约定。
 */
export const hashPassword = (plain: string) => md5(plain.trim())

/**
 * 注册、重置密码、修改密码的新密码：传明文，由后端 register/resetPassword/changePassword 再 MD5 一次入库。
 * 切勿与 hashPassword 混用，否则会出现双重 MD5，导致密码登录失败。
 */
export const plainPassword = (plain: string) => plain.trim()
