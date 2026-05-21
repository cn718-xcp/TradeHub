<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  arbitrateAfterSaleByAdmin,
  getAfterSaleDetailByAdmin,
  getPendingArbitrationAfterSalesByAdmin,
} from '../../api/admin'
import type { AfterSale } from '../../api/order'
import {
  AFTER_SALE_STATUS_LABEL,
  AFTER_SALE_TYPE_LABEL,
  ARBITRATE_RESULT,
  ARBITRATE_RESULT_LABEL,
  ARBITRATE_STATUS_LABEL,
} from '../../constants/order'
import { fitsJavaLong, toApiLongField, toIdString } from '../../utils/id'

const list = ref<AfterSale[]>([])
const total = ref(0)
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)

const detailVisible = ref(false)
const detail = ref<AfterSale | null>(null)
const detailLoading = ref(false)

const arbitrateVisible = ref(false)
const arbitrateTarget = ref<AfterSale | null>(null)
const arbitrateForm = reactive({
  arbitrateResult: ARBITRATE_RESULT.SUPPORT_BUYER as 1 | 2,
  arbitrateReason: '',
})
const arbitrateSubmitting = ref(false)

const load = async () => {
  loading.value = true
  try {
    const res = await getPendingArbitrationAfterSalesByAdmin({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    })
    list.value = res.data?.records || []
    total.value = res.data?.total ?? list.value.length
  } finally {
    loading.value = false
  }
}

const showDetail = async (row: AfterSale) => {
  const id = toIdString(row.id)
  if (!id) return
  detailLoading.value = true
  detailVisible.value = true
  detail.value = null
  try {
    const res = await getAfterSaleDetailByAdmin(id)
    detail.value = res.data ?? row
  } catch {
    detail.value = row
  } finally {
    detailLoading.value = false
  }
}

const openArbitrate = (row: AfterSale) => {
  arbitrateTarget.value = row
  arbitrateForm.arbitrateResult = ARBITRATE_RESULT.SUPPORT_BUYER
  arbitrateForm.arbitrateReason = ''
  arbitrateVisible.value = true
}

const submitArbitrate = async () => {
  const row = arbitrateTarget.value
  if (!row) return
  const idStr = toIdString(row.id)
  if (!idStr || !fitsJavaLong(idStr)) {
    ElMessage.warning('售后 ID 无效')
    return
  }
  const reason = arbitrateForm.arbitrateReason.trim()
  if (!reason) {
    ElMessage.warning('请填写仲裁说明')
    return
  }
  const afterSaleIdForApi = toApiLongField(idStr)
  if (typeof afterSaleIdForApi !== 'number') {
    ElMessage.warning('售后 ID 无效')
    return
  }
  arbitrateSubmitting.value = true
  try {
    await arbitrateAfterSaleByAdmin({
      afterSaleId: afterSaleIdForApi,
      arbitrateResult: arbitrateForm.arbitrateResult,
      arbitrateReason: reason,
    })
    ElMessage.success('仲裁已提交')
    arbitrateVisible.value = false
    await load()
  } finally {
    arbitrateSubmitting.value = false
  }
}

const onPageChange = (page: number) => {
  pageNum.value = page
  load()
}

onMounted(load)
</script>

<template>
  <div class="admin-page th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">售后仲裁</h1>
      <p class="th-page-subtitle">处理待仲裁的售后申请</p>
    </div>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <span>待仲裁售后</span>
        <el-button type="primary" link @click="load">刷新</el-button>
      </div>
    </template>
    <p class="hint">
      卖家拒绝售后后进入本列表。请根据订单号、退款金额与拒绝原因裁定，无需手动查询数据库或填写售后 ID。
    </p>

    <el-table :data="list" v-loading="loading" row-key="id">
      <el-table-column prop="id" label="售后 ID" width="100" />
      <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip />
      <el-table-column prop="productName" label="商品" min-width="140" show-overflow-tooltip />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">
          {{ AFTER_SALE_TYPE_LABEL[row.type] ?? row.type }}
        </template>
      </el-table-column>
      <el-table-column prop="refundAmount" label="退款金额" width="100">
        <template #default="{ row }">￥{{ row.refundAmount }}</template>
      </el-table-column>
      <el-table-column label="售后状态" width="100">
        <template #default="{ row }">
          {{ AFTER_SALE_STATUS_LABEL[row.status] ?? row.status }}
        </template>
      </el-table-column>
      <el-table-column label="仲裁状态" width="100">
        <template #default="{ row }">
          {{ ARBITRATE_STATUS_LABEL[row.arbitrateStatus] ?? row.arbitrateStatus }}
        </template>
      </el-table-column>
      <el-table-column prop="rejectReason" label="卖家拒绝原因" min-width="160" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" width="170" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="showDetail(row)">详情</el-button>
          <el-button size="small" type="primary" @click="openArbitrate(row)">仲裁</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && list.length === 0" description="暂无待仲裁售后" class="mt" />

    <el-pagination
      v-if="total > pageSize"
      class="pager"
      background
      layout="total, prev, pager, next"
      :total="total"
      :page-size="pageSize"
      :current-page="pageNum"
      @current-change="onPageChange"
    />
  </el-card>

  <el-dialog v-model="detailVisible" title="售后详情" width="680px">
    <div v-loading="detailLoading">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="售后 ID">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="商品">{{ detail.productName }}</el-descriptions-item>
          <el-descriptions-item label="订单金额">￥{{ detail.orderPrice }}</el-descriptions-item>
          <el-descriptions-item label="申请退款">￥{{ detail.refundAmount }}</el-descriptions-item>
          <el-descriptions-item label="申请原因">{{ detail.reason }}</el-descriptions-item>
          <el-descriptions-item v-if="detail.description" label="问题描述">
            {{ detail.description }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.rejectReason" label="卖家拒绝原因">
            {{ detail.rejectReason }}
          </el-descriptions-item>
          <el-descriptions-item label="买家 ID">{{ detail.buyerId }}</el-descriptions-item>
          <el-descriptions-item label="卖家 ID">{{ detail.sellerId }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ detail.createTime }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
  </el-dialog>

  <el-dialog v-model="arbitrateVisible" title="售后仲裁" width="480px" destroy-on-close>
    <template v-if="arbitrateTarget">
      <p class="arbitrate-meta">
        售后 ID：<strong>{{ arbitrateTarget.id }}</strong> · 订单号 {{ arbitrateTarget.orderNo }}
      </p>
      <el-form label-width="96px">
        <el-form-item label="仲裁结果" required>
          <el-radio-group v-model="arbitrateForm.arbitrateResult">
            <el-radio :value="ARBITRATE_RESULT.SUPPORT_BUYER">
              {{ ARBITRATE_RESULT_LABEL[ARBITRATE_RESULT.SUPPORT_BUYER] }}
            </el-radio>
            <el-radio :value="ARBITRATE_RESULT.SUPPORT_SELLER">
              {{ ARBITRATE_RESULT_LABEL[ARBITRATE_RESULT.SUPPORT_SELLER] }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="仲裁说明" required>
          <el-input
            v-model="arbitrateForm.arbitrateReason"
            type="textarea"
            :rows="4"
            placeholder="请说明裁定依据"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
    </template>
    <template #footer>
      <el-button @click="arbitrateVisible = false">取消</el-button>
      <el-button type="primary" :loading="arbitrateSubmitting" @click="submitArbitrate">
        提交仲裁
      </el-button>
    </template>
  </el-dialog>
  </div>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.hint {
  margin: 0 0 16px;
  color: #909399;
  font-size: 13px;
  line-height: 1.5;
}
.mt {
  margin-top: 16px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
.arbitrate-meta {
  margin: 0 0 16px;
  color: #606266;
  font-size: 14px;
}
</style>
