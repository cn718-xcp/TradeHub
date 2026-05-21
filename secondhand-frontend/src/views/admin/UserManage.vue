<script setup lang="ts">

import { onMounted, reactive, ref } from 'vue'

import { ElMessage } from 'element-plus'

import {

  banUserByAdmin,

  getUserDetailByAdmin,

  getUserListByAdmin,

  unbanUserByAdmin,

  updateUserByAdmin,

  type UserAccount,

  type UserDetailVO,

} from '../../api/admin'

import {

  isUserAccountBanned,

  isUserAccountNormal,

  USER_ACCOUNT_STATUS,

} from '../../constants/userAccount'
import type { EntityId } from '../../types/id'

const query = reactive({

  phone: '',

  status: undefined as number | undefined,

})

const list = ref<UserAccount[]>([])

const loading = ref(false)

const detail = ref<UserDetailVO | null>(null)

const detailVisible = ref(false)

const editVisible = ref(false)

const editing = reactive({

  id: '' as EntityId,

  nickname: '',

  avatar: '',

  introduction: '',

  realName: '',

  idCard: '',

  creditScore: 100,

})



const load = async () => {

  loading.value = true

  try {

    const res = await getUserListByAdmin({ pageNum: 1, pageSize: 20, ...query })

    list.value = res.data?.records || []

  } finally {

    loading.value = false

  }

}



const showDetail = async (id: EntityId) => {

  const res = await getUserDetailByAdmin(id)

  if (!res.data) {

    ElMessage.warning('未获取到用户详情')

    return

  }

  detail.value = res.data

  detailVisible.value = true

}



const openEdit = async (id: EntityId) => {

  const res = await getUserDetailByAdmin(id)

  if (!res.data?.userInfo) {

    ElMessage.warning('该用户暂无扩展资料，无法编辑')

    return

  }



  const info = res.data.userInfo

  editing.id = id

  editing.nickname = info.nickname ?? ''

  editing.avatar = info.avatar ?? ''

  editing.introduction = info.introduction ?? ''

  editing.realName = info.realName ?? ''

  editing.idCard = info.idCard ?? ''

  editing.creditScore = info.creditScore ?? 0

  editVisible.value = true

}



const saveEdit = async () => {

  await updateUserByAdmin(editing.id, editing)

  ElMessage.success('更新成功')

  editVisible.value = false

  await load()

}



const toggleBan = async (item: UserAccount) => {

  if (isUserAccountNormal(item.status)) {

    await banUserByAdmin(item.id)

    ElMessage.success('已封禁')

  } else if (isUserAccountBanned(item.status)) {

    await unbanUserByAdmin(item.id)

    ElMessage.success('已解封')

  } else {

    ElMessage.warning(`未知用户状态：${item.status}`)

    return

  }

  await load()

}



const maskIdCard = (id?: string) => {
  if (!id) return '—'
  if (id.length <= 8) return '****'
  return `${id.slice(0, 4)}****${id.slice(-4)}`
}

onMounted(load)

</script>



<template>
  <div class="admin-page th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">用户管理</h1>
      <p class="th-page-subtitle">管理平台注册用户</p>
    </div>
  <el-card shadow="hover">

    <el-form inline>

      <el-form-item label="手机号"><el-input v-model="query.phone" clearable /></el-form-item>

      <el-form-item label="状态">

        <el-select v-model="query.status" clearable style="width: 120px">

          <el-option label="正常" :value="USER_ACCOUNT_STATUS.NORMAL" />

          <el-option label="封禁" :value="USER_ACCOUNT_STATUS.BANNED" />

        </el-select>

      </el-form-item>

      <el-form-item><el-button type="primary" @click="load">搜索</el-button></el-form-item>

    </el-form>



    <el-table :data="list" v-loading="loading">

      <el-table-column prop="id" label="ID" width="80" />

      <el-table-column prop="phone" label="手机号" />

      <el-table-column prop="status" label="状态">

        <template #default="{ row }">

          <el-tag :type="isUserAccountNormal(row.status) ? 'success' : 'danger'">

            {{ isUserAccountNormal(row.status) ? '正常' : '封禁' }}

          </el-tag>

        </template>

      </el-table-column>

      <el-table-column label="操作" width="260">

        <template #default="{ row }">

          <el-space>

            <el-button size="small" @click="showDetail(row.id)">详情</el-button>

            <el-button size="small" type="primary" @click="openEdit(row.id)">编辑</el-button>

            <el-button

              size="small"

              :type="isUserAccountNormal(row.status) ? 'danger' : 'success'"

              @click="toggleBan(row)"

            >

              {{ isUserAccountNormal(row.status) ? '封禁' : '解封' }}

            </el-button>

          </el-space>

        </template>

      </el-table-column>

    </el-table>

  </el-card>



  <el-dialog v-model="detailVisible" title="用户详情" width="640px">
    <template v-if="detail?.userAccount">
      <div class="detail-section">
        <div class="detail-section-title">账号信息</div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户 ID">{{ detail.userAccount.id }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detail.userAccount.phone }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag
              :type="isUserAccountNormal(detail.userAccount.status) ? 'success' : 'danger'"
              size="small"
            >
              {{ isUserAccountNormal(detail.userAccount.status) ? '正常' : '封禁' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="密码">已加密存储</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ detail.userAccount.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ detail.userAccount.updateTime }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div v-if="detail.userInfo" class="detail-section">
        <div class="detail-section-title">资料信息</div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="昵称">{{ detail.userInfo.nickname || '—' }}</el-descriptions-item>
          <el-descriptions-item label="信用分">{{ detail.userInfo.creditScore ?? '—' }}</el-descriptions-item>
          <el-descriptions-item label="头像" :span="2">
            <el-avatar v-if="detail.userInfo.avatar" :src="detail.userInfo.avatar" :size="48" />
            <span v-else>—</span>
          </el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ detail.userInfo.realName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="身份证">{{ maskIdCard(detail.userInfo.idCard) }}</el-descriptions-item>
          <el-descriptions-item label="简介" :span="2">
            {{ detail.userInfo.introduction || '—' }}
          </el-descriptions-item>
          <el-descriptions-item label="资料创建">{{ detail.userInfo.createTime }}</el-descriptions-item>
          <el-descriptions-item label="资料更新">{{ detail.userInfo.updateTime }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <el-empty v-else description="该用户暂无扩展资料" :image-size="72" />
    </template>
  </el-dialog>



  <el-dialog v-model="editVisible" title="编辑用户信息" width="560px">

    <el-form label-width="100px">

      <el-form-item label="昵称"><el-input v-model="editing.nickname" /></el-form-item>

      <el-form-item label="头像"><el-input v-model="editing.avatar" /></el-form-item>

      <el-form-item label="简介"><el-input v-model="editing.introduction" /></el-form-item>

      <el-form-item label="真实姓名"><el-input v-model="editing.realName" /></el-form-item>

      <el-form-item label="身份证"><el-input v-model="editing.idCard" /></el-form-item>

      <el-form-item label="信用分"><el-input-number v-model="editing.creditScore" :min="0" /></el-form-item>

    </el-form>

    <template #footer>

      <el-button @click="editVisible = false">取消</el-button>

      <el-button type="primary" @click="saveEdit">保存</el-button>

    </template>

  </el-dialog>
  </div>
</template>

<style scoped>
.detail-section + .detail-section {
  margin-top: 20px;
}

.detail-section-title {
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
</style>

