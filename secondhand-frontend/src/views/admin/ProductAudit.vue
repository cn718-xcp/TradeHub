<script setup lang="ts">

import { computed, onMounted, reactive, ref } from 'vue'

import { ElMessage } from 'element-plus'

import {

  auditProductByAdmin,

  extractAdminProductRecords,

  getPendingProductsByAdmin,

  getViolationProductsByAdmin,

} from '../../api/admin'

import type { Product, ProductAuditDTO } from '../../api/product'

import {

  PRODUCT_AUDIT_ACTION,

  PRODUCT_AUDIT_STATUS,

  PRODUCT_AUDIT_STATUS_LABEL,

} from '../../constants/product'



const active = ref('pending')

const list = ref<Product[]>([])

const loading = ref(false)

const dialogVisible = ref(false)

const current = ref<Product | null>(null)

const form = reactive<{ auditStatus: 1 | 2; rejectReason: string }>({

  auditStatus: PRODUCT_AUDIT_ACTION.PASS,

  rejectReason: '',

})



/** 列表 Tab 对应后端 auditStatus 查询参数 */

const auditStatusByTab: Record<string, number | undefined> = {

  pending: PRODUCT_AUDIT_STATUS.PENDING_MANUAL,

  pass: PRODUCT_AUDIT_STATUS.PASS,

  reject: PRODUCT_AUDIT_STATUS.REJECT,

}



const canAudit = computed(() => active.value === 'pending')



const auditStatusLabel = (value?: number) =>

  value != null ? PRODUCT_AUDIT_STATUS_LABEL[value] || String(value) : '-'



const load = async () => {

  loading.value = true

  try {

    if (active.value === 'violation') {

      const res = await getViolationProductsByAdmin({ pageNum: 1, pageSize: 50 })

      list.value = extractAdminProductRecords(res.data)

    } else {

      const res = await getPendingProductsByAdmin({

        pageNum: 1,

        pageSize: 50,

        auditStatus: auditStatusByTab[active.value],

      })

      list.value = extractAdminProductRecords(res.data)

    }

  } finally {

    loading.value = false

  }

}



const openAudit = (row: Product) => {

  current.value = row

  form.auditStatus = PRODUCT_AUDIT_ACTION.PASS

  form.rejectReason = row.rejectReason || ''

  dialogVisible.value = true

}



const submitAudit = async () => {

  if (!current.value?.id) return

  if (form.auditStatus === PRODUCT_AUDIT_ACTION.REJECT && !form.rejectReason.trim()) {

    ElMessage.warning('请填写驳回原因')

    return

  }



  const payload: ProductAuditDTO = {

    productId: current.value.id,

    title: current.value.title,

    description: current.value.description,

    imageUrls: current.value.coverImage ? [current.value.coverImage] : undefined,

    auditStatus: form.auditStatus,

    rejectReason: form.auditStatus === PRODUCT_AUDIT_ACTION.REJECT ? form.rejectReason : undefined,

  }



  await auditProductByAdmin(payload)

  ElMessage.success('审核完成')

  dialogVisible.value = false

  await load()

}



onMounted(load)

</script>



<template>
  <div class="admin-page th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">商品审核</h1>
      <p class="th-page-subtitle">审核待上架商品与 AI 初筛结果</p>
    </div>
  <el-card shadow="hover">

    <el-alert

      type="info"

      :closable="false"

      show-icon

      title="审核流程：用户发布 → AI 初筛（通过自动上架）→ AI 存疑/驳回进入「待人工复核」→ 管理员终审"

      class="flow-tip"

    />

    <el-tabs v-model="active" @tab-change="load">

      <el-tab-pane label="待人工复核" name="pending" />

      <el-tab-pane label="审核通过" name="pass" />

      <el-tab-pane label="审核驳回" name="reject" />

      <el-tab-pane label="违规下架" name="violation" />

    </el-tabs>

    <el-table :data="list" v-loading="loading">

      <el-table-column prop="id" label="ID" width="90" />

      <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />

      <el-table-column prop="price" label="价格" width="120" />

      <el-table-column label="审核状态" width="120">

        <template #default="{ row }">{{ auditStatusLabel(row.auditStatus) }}</template>

      </el-table-column>

      <el-table-column

        v-if="active === 'pending'"

        label="AI初筛意见"

        min-width="180"

        show-overflow-tooltip

      >

        <template #default="{ row }">{{ row.rejectReason || '—' }}</template>

      </el-table-column>

      <el-table-column

        v-else-if="active === 'reject' || active === 'violation'"

        label="驳回原因"

        min-width="180"

        show-overflow-tooltip

      >

        <template #default="{ row }">{{ row.rejectReason || '—' }}</template>

      </el-table-column>

      <el-table-column label="操作" width="220">

        <template #default="{ row }">

          <el-button v-if="canAudit" size="small" type="primary" @click="openAudit(row)">

            终审

          </el-button>

          <el-button v-else size="small" disabled>仅待复核可操作</el-button>

        </template>

      </el-table-column>

    </el-table>

  </el-card>



  <el-dialog v-model="dialogVisible" title="商品人工终审" width="520px">

    <p v-if="current?.rejectReason" class="ai-hint">

      AI 初筛意见：{{ current.rejectReason }}

    </p>

    <el-form label-width="90px">

      <el-form-item label="终审结果">

        <el-radio-group v-model="form.auditStatus">

          <el-radio :value="PRODUCT_AUDIT_ACTION.PASS">通过并上架</el-radio>

          <el-radio :value="PRODUCT_AUDIT_ACTION.REJECT">驳回并下架</el-radio>

        </el-radio-group>

      </el-form-item>

      <el-form-item v-if="form.auditStatus === PRODUCT_AUDIT_ACTION.REJECT" label="驳回原因">

        <el-input v-model="form.rejectReason" type="textarea" placeholder="可沿用或修改 AI 初筛意见" />

      </el-form-item>

    </el-form>

    <template #footer>

      <el-button @click="dialogVisible = false">取消</el-button>

      <el-button type="primary" @click="submitAudit">提交</el-button>

    </template>

  </el-dialog>
  </div>
</template>



<style scoped>

.flow-tip {

  margin-bottom: 16px;

}

.ai-hint {

  margin: 0 0 12px;

  padding: 8px 12px;

  background: var(--el-fill-color-light);

  border-radius: 4px;

  font-size: 13px;

  color: var(--el-text-color-secondary);

}

</style>

