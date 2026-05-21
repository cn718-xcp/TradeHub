<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { UploadFile } from 'element-plus'
import { uploadFile } from '../../api/file'
import {
  changePassword,
  getCurrentUserInfo,
  updateUserInfo,
  userLogout,
  type UpdateUserInfoDTO,
} from '../../api/user'
import { getFavoriteList, getNotificationList } from '../../api/interaction'
import { getMyProducts } from '../../api/product'
import { useAuthStore } from '../../stores/auth'
import { hashPassword, plainPassword } from '../../utils/password'
import { parseUserInfoFromApi, toAuthUserInfo } from '../../utils/userProfile'
import { useUserDisplayName } from '../../composables/useUserDisplayName'
import { resolveMediaUrl } from '../../utils/media'

const router = useRouter()
const authStore = useAuthStore()
const { setCachedName, setCachedAvatar } = useUserDisplayName()
const profileText = ref('')
const myProductCount = ref(0)
const favoriteCount = ref(0)
const noticeCount = ref(0)
const editVisible = ref(false)
const avatarUploading = ref(false)
const editForm = reactive<UpdateUserInfoDTO>({
  nickname: '',
  avatar: '',
  introduction: '',
})

const displayNickname = computed(
  () =>
    editForm.nickname?.trim() ||
    authStore.userInfo?.nickname?.trim() ||
    authStore.userInfo?.username ||
    '用户',
)

const displayAvatarSrc = computed(() =>
  resolveMediaUrl(
    editForm.avatar?.trim() || authStore.userInfo?.avatar?.trim() || undefined,
  ),
)

const load = async () => {
  const [userResult, productResult, favoriteResult, noticeResult] = await Promise.allSettled([
    getCurrentUserInfo(),
    getMyProducts(),
    getFavoriteList(),
    getNotificationList(),
  ])

  if (userResult.status === 'fulfilled') {
    const parsed = parseUserInfoFromApi(userResult.value.data, {
      username: authStore.userInfo?.username,
    })
    authStore.setUserInfo(toAuthUserInfo(parsed))

    profileText.value = parsed.introduction || ''
    editForm.nickname = parsed.nickname || parsed.username
    editForm.avatar = parsed.avatar || ''
    editForm.introduction = parsed.introduction || ''
  }

  if (productResult.status === 'fulfilled') {
    myProductCount.value = productResult.value.data?.length || 0
  }
  if (favoriteResult.status === 'fulfilled') {
    favoriteCount.value = favoriteResult.value.data?.length || 0
  }
  if (noticeResult.status === 'fulfilled') {
    noticeCount.value = noticeResult.value.data?.length || 0
  }
}

const openEditProfile = () => {
  editVisible.value = true
}

const handleAvatarChange = async (file: UploadFile) => {
  if (!file.raw || avatarUploading.value) return
  avatarUploading.value = true
  try {
    const res = await uploadFile(file.raw)
    const url = res.data?.url
    if (!url) {
      ElMessage.error('头像上传失败')
      return
    }
    editForm.avatar = url
    ElMessage.success('头像已上传')
  } catch {
    ElMessage.error('头像上传失败')
  } finally {
    avatarUploading.value = false
  }
}

const saveProfile = async () => {
  await updateUserInfo({
    nickname: editForm.nickname?.trim() || undefined,
    avatar: editForm.avatar?.trim() || undefined,
    introduction: editForm.introduction?.trim() || undefined,
  })
  const nickname = editForm.nickname?.trim()
  const avatar = editForm.avatar?.trim()
  if (authStore.userInfo?.id) {
    if (nickname) setCachedName(authStore.userInfo.id, nickname)
    if (avatar) setCachedAvatar(authStore.userInfo.id, avatar)
  }
  ElMessage.success('资料已更新')
  editVisible.value = false
  await load()
}

const handleLogout = async () => {
  await userLogout()
  authStore.clearUserAuth()
  await router.push('/login')
}

const handleChangePassword = async () => {
  try {
    const { value: oldPassword } = await ElMessageBox.prompt('请输入当前密码', '修改密码', {
      inputType: 'password',
      confirmButtonText: '下一步',
      cancelButtonText: '取消',
    })
    if (!oldPassword?.trim()) {
      ElMessage.warning('请输入当前密码')
      return
    }

    const { value: newPassword } = await ElMessageBox.prompt('请输入新密码', '修改密码', {
      inputType: 'password',
      confirmButtonText: '确认',
      cancelButtonText: '取消',
    })
    if (!newPassword?.trim()) {
      ElMessage.warning('请输入新密码')
      return
    }

    await changePassword({
      oldPassword: hashPassword(oldPassword),
      newPassword: plainPassword(newPassword),
    })
    ElMessage.success('密码修改成功')
  } catch {
    // 用户取消
  }
}

onMounted(load)
</script>

<template>
  <div class="page th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">个人中心</h1>
      <p class="th-page-subtitle">管理您的账户与交易</p>
    </div>
    <el-card class="user-card" shadow="hover">
      <div class="head">
        <el-avatar :size="64" :src="displayAvatarSrc">{{ displayNickname.slice(0, 1) }}</el-avatar>
        <div>
          <h3>{{ displayNickname }}</h3>
          <p class="desc">{{ profileText || '欢迎来到个人中心' }}</p>
        </div>
        <el-button type="primary" link @click="openEditProfile">编辑资料</el-button>
      </div>
    </el-card>

    <el-card class="menu-card" shadow="hover">
      <el-menu class="profile-menu">
        <el-menu-item @click="router.push('/user/my-products')">
          我发布的商品（{{ myProductCount }}）
        </el-menu-item>
        <el-menu-item @click="router.push('/user/orders')">我买到的</el-menu-item>
        <el-menu-item @click="router.push('/user/orders?role=sold')">我卖出的</el-menu-item>
        <el-menu-item @click="router.push('/user/favorites')">我的收藏（{{ favoriteCount }}）</el-menu-item>
        <el-menu-item @click="router.push('/user/address')">收货地址管理</el-menu-item>
        <el-menu-item @click="router.push('/user/messages')">私信/消息列表（{{ noticeCount }}）</el-menu-item>
        <el-menu-item @click="router.push('/user/publish')">发布闲置</el-menu-item>
        <el-menu-item @click="handleChangePassword">修改密码</el-menu-item>
        <el-menu-item @click="handleLogout">退出登录</el-menu-item>
      </el-menu>
    </el-card>

    <el-dialog v-model="editVisible" title="编辑个人资料" width="480px">
      <el-form label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="昵称" />
        </el-form-item>
        <el-form-item label="头像">
          <div class="avatar-edit">
            <el-avatar :size="72" :src="displayAvatarSrc">
              {{ displayNickname.slice(0, 1) }}
            </el-avatar>
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              accept="image/*"
              :disabled="avatarUploading"
              :on-change="handleAvatarChange"
            >
              <el-button type="primary" link :loading="avatarUploading">
                {{ avatarUploading ? '上传中…' : '上传头像' }}
              </el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="editForm.introduction" type="textarea" :rows="3" placeholder="个人简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  max-width: 720px;
  margin: 0 auto;
}

.user-card,
.menu-card {
  margin-bottom: 16px;
}

.head {
  display: flex;
  gap: 20px;
  align-items: center;
}

.head h3 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
}

.desc {
  margin: 0;
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.5;
}

.profile-menu :deep(.el-menu-item) {
  height: 52px;
  font-size: 15px;
  border-radius: 8px;
  margin: 4px 8px;
  transition: all var(--transition-fast);
}

.profile-menu :deep(.el-menu-item:hover) {
  background: rgba(26, 58, 92, 0.06);
  color: var(--th-navy-700);
}

.avatar-edit {
  display: flex;
  align-items: center;
  gap: 16px;
}
</style>
