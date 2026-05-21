<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getCurrentUserInfo,
  resetPassword,
  sendLoginCode,
  sendResetCode,
  userLogin,
  userRegister,
  type LoginDTO,
  type RegisterDTO,
  type ResetPasswordDTO,
} from '../../api/user'
import { useAuthStore } from '../../stores/auth'
import { hashPassword, plainPassword } from '../../utils/password'
import { parseUserInfoFromApi, toAuthUserInfo } from '../../utils/userProfile'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const activeTab = ref<'login' | 'register' | 'reset'>('login')
const loginMode = ref<'code' | 'password'>('code')
const submitting = ref(false)

const loginForm = reactive<LoginDTO>({
  phone: '',
  code: '',
  password: '',
  loginType: 1,
})

const registerForm = reactive<RegisterDTO>({
  phone: '',
  code: '',
  password: '',
  nickname: '',
})

const resetForm = reactive<ResetPasswordDTO>({
  phone: '',
  code: '',
  newPassword: '',
})

const requirePhone = (phone?: string) => {
  const value = phone?.trim()
  if (!value) {
    ElMessage.warning('请先输入手机号')
    return null
  }
  return value
}

const sendCode = async (phone?: string) => {
  const value = requirePhone(phone)
  if (!value) return
  await sendLoginCode(value)
  ElMessage.success('验证码已发送')
}

const sendResetPasswordCode = async () => {
  const value = requirePhone(resetForm.phone)
  if (!value) return
  await sendResetCode(value)
  ElMessage.success('重置验证码已发送')
}

const loadUserProfileAfterLogin = async (phone?: string) => {
  try {
    const infoRes = await getCurrentUserInfo()
    const profile = parseUserInfoFromApi(infoRes.data, { phone, username: phone })
    authStore.setUserInfo(toAuthUserInfo(profile))
  } catch {
    authStore.setUserInfo(toAuthUserInfo(parseUserInfoFromApi(null, { phone, username: phone })))
  }
}

const submitLogin = async () => {
  const phone = requirePhone(loginForm.phone)
  if (!phone) return

  submitting.value = true
  try {
    const loginType = loginMode.value === 'code' ? 1 : 2
    const payload: LoginDTO = {
      phone,
      loginType,
      code: loginMode.value === 'code' ? loginForm.code : undefined,
      password:
        loginMode.value === 'password' && loginForm.password
          ? hashPassword(loginForm.password)
          : undefined,
    }

    const { data } = await userLogin(payload)
    authStore.setUserToken(data || '')
    await loadUserProfileAfterLogin(phone)
    ElMessage.success('登录成功')
    await router.push((route.query.redirect as string) || '/user')
  } finally {
    submitting.value = false
  }
}

const submitRegister = async () => {
  const phone = requirePhone(registerForm.phone)
  if (!phone) return
  if (!registerForm.password?.trim()) {
    ElMessage.warning('请输入密码')
    return
  }

  submitting.value = true
  try {
    await userRegister({
      phone,
      code: registerForm.code,
      nickname: registerForm.nickname,
      password: plainPassword(registerForm.password),
    })
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
  } finally {
    submitting.value = false
  }
}

const submitResetPassword = async () => {
  const phone = requirePhone(resetForm.phone)
  if (!phone) return
  if (!resetForm.code?.trim()) {
    ElMessage.warning('请输入验证码')
    return
  }
  if (!resetForm.newPassword?.trim()) {
    ElMessage.warning('请输入新密码')
    return
  }

  submitting.value = true
  try {
    await resetPassword({
      phone,
      code: resetForm.code,
      newPassword: plainPassword(resetForm.newPassword),
    })
    ElMessage.success('密码已重置，请登录')
    activeTab.value = 'login'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="th-auth-page">
    <el-card class="th-auth-card auth-card">
      <div class="th-auth-brand">
        <div class="logo-mark">T</div>
        <h1>TradeHub</h1>
        <p>专业二手交易平台 · 用户中心</p>
      </div>

      <el-tabs v-model="activeTab" stretch class="auth-tabs">
        <el-tab-pane label="登录" name="login">
          <el-radio-group v-model="loginMode" size="small" class="mb-16">
            <el-radio-button label="验证码登录" value="code" />
            <el-radio-button label="密码登录" value="password" />
          </el-radio-group>

          <el-form label-position="top">
            <el-form-item label="手机号">
              <el-input v-model="loginForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item v-if="loginMode === 'code'" label="验证码">
              <el-input v-model="loginForm.code" placeholder="请输入验证码">
                <template #append>
                  <el-button @click="sendCode(loginForm.phone)">发送</el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item v-else label="密码">
              <el-input v-model="loginForm.password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-button type="primary" :loading="submitting" class="full" @click="submitLogin">登录</el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form label-position="top">
            <el-form-item label="手机号">
              <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="验证码">
              <el-input v-model="registerForm.code" placeholder="请输入验证码">
                <template #append>
                  <el-button @click="sendCode(registerForm.phone)">发送</el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="registerForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="registerForm.password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-button type="success" :loading="submitting" class="full" @click="submitRegister">注册</el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="找回密码" name="reset">
          <el-form label-position="top">
            <el-form-item label="手机号">
              <el-input v-model="resetForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="验证码">
              <el-input v-model="resetForm.code" placeholder="请输入验证码">
                <template #append>
                  <el-button @click="sendResetPasswordCode">发送</el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="resetForm.newPassword" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-button type="warning" :loading="submitting" class="full" @click="submitResetPassword">
              重置密码
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.auth-card {
  padding: 8px 4px 4px;
}

.auth-card :deep(.el-card__body) {
  padding: 20px 24px 28px;
}

.auth-tabs :deep(.el-tabs__item.is-active) {
  color: var(--th-navy-700);
  font-weight: 600;
}

.auth-tabs :deep(.el-tabs__active-bar) {
  background-color: var(--th-gold-500);
}

.full {
  width: 100%;
  margin-top: 4px;
}

.mb-16 {
  margin-bottom: 16px;
}
</style>
