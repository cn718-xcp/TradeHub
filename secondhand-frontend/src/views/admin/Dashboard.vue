<script setup lang="ts">
import { computed, defineAsyncComponent, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  getOrderStatisticsByAdmin,
  getProductStatisticsByAdmin,
  getStatisticsTrendByAdmin,
  getUserStatisticsByAdmin,
  getViolationReviewsByAdmin,
  type StatisticsTrendVO,
} from '../../api/admin'

const router = useRouter()
const TrendChart = defineAsyncComponent(() => import('../../components/TrendChart.vue'))

const userStat = ref({ totalUsers: 0, todayNewUsers: 0, activeUsers: 0, bannedUsers: 0 })
const productStat = ref({
  totalProducts: 0,
  todayNewProducts: 0,
  pendingAuditProducts: 0,
  onSaleProducts: 0,
  violationProducts: 0,
  pendingProductReports: 0,
})
const orderStat = ref({
  totalOrders: 0,
  todayOrders: 0,
  totalTransactionAmount: 0,
  todayTransactionAmount: 0,
  pendingPaymentOrders: 0,
  pendingDeliveryOrders: 0,
  completedOrders: 0,
  pendingArbitrationAfterSales: 0,
})
const pendingReviewReportCount = ref(0)
const trendData = ref<StatisticsTrendVO | null>(null)
const trendLoading = ref(true)
const trendLoadFailed = ref(false)

const formatMoney = (amount?: number) => Number(amount ?? 0).toFixed(2)

const pendingReportCount = computed(
  () => (productStat.value.pendingProductReports ?? 0) + pendingReviewReportCount.value,
)

const statCards = computed(() => [
  { label: '用户总数', value: String(userStat.value.totalUsers), type: 'num' as const },
  { label: '今日新增', value: String(userStat.value.todayNewUsers), type: 'num' as const },
  { label: '商品总数', value: String(productStat.value.totalProducts), type: 'num' as const },
  { label: '订单总数', value: String(orderStat.value.totalOrders), type: 'num' as const },
  {
    label: '交易额',
    value: formatMoney(orderStat.value.totalTransactionAmount),
    type: 'money' as const,
  },
])

onMounted(async () => {
  const [u, p, o, r, trend] = await Promise.all([
    getUserStatisticsByAdmin(),
    getProductStatisticsByAdmin(),
    getOrderStatisticsByAdmin(),
    getViolationReviewsByAdmin({ pageNum: 1, pageSize: 999 }),
    getStatisticsTrendByAdmin(7).catch(() => ({ data: null })),
  ])
  if (u.data) userStat.value = u.data
  if (p.data) productStat.value = { ...productStat.value, ...p.data }
  if (o.data) orderStat.value = { ...orderStat.value, ...o.data }
  const reviewList = Array.isArray(r.data) ? r.data : []
  pendingReviewReportCount.value = reviewList.length
  trendLoading.value = false
  if (trend.data?.dates?.length) {
    trendData.value = trend.data
  } else {
    trendLoadFailed.value = true
  }
})
</script>

<template>
  <div class="dashboard th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">数据控制台</h1>
      <p class="th-page-subtitle">TradeHub 平台运营概览</p>
    </div>
    <div class="stat-grid">
      <div
        v-for="item in statCards"
        :key="item.label"
        class="stat-card"
        :class="{ 'stat-card--money': item.type === 'money' }"
      >
        <div class="stat-label">{{ item.label }}</div>
        <div v-if="item.type === 'money'" class="stat-value stat-value--money">
          <span class="currency">￥</span>
          <span class="amount">{{ item.value }}</span>
        </div>
        <div v-else class="stat-value">{{ item.value }}</div>
      </div>
    </div>

    <el-row :gutter="16" class="section-row">
      <el-col :span="12">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <span class="panel-title">近 7 日平台趋势</span>
          </template>
          <TrendChart
            v-if="!trendLoadFailed"
            :data="trendData"
            :loading="trendLoading"
          />
          <el-empty v-else description="趋势数据加载失败，请确认后端已启动并重新编译" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <span class="panel-title">待办提醒</span>
          </template>
          <el-descriptions :column="1" border class="todo-desc">
            <el-descriptions-item label="待人工复核商品">
              {{ productStat.pendingAuditProducts ?? 0 }}
            </el-descriptions-item>
            <el-descriptions-item label="待处理举报">
              <span class="todo-main">{{ pendingReportCount }}</span>
              <span class="todo-sub">
                商品 {{ productStat.pendingProductReports ?? 0 }} · 评价 {{ pendingReviewReportCount }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="待仲裁售后">
              <el-link
                v-if="(orderStat.pendingArbitrationAfterSales ?? 0) > 0"
                type="primary"
                @click="router.push('/admin/aftersales')"
              >
                {{ orderStat.pendingArbitrationAfterSales }}
              </el-link>
              <span v-else>0</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.dashboard {
  min-width: 0;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 16px;
}

@media (max-width: 1200px) {
  .stat-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

.stat-card {
  min-width: 0;
  padding: 22px 20px;
  background: var(--surface);
  border-radius: var(--card-radius);
  border: 1px solid var(--border-light);
  box-shadow: var(--card-shadow);
  overflow: hidden;
  transition: transform var(--transition-fast), box-shadow var(--transition-normal);
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--card-shadow-hover);
}

.stat-card--money {
  background: linear-gradient(135deg, rgba(201, 162, 39, 0.08) 0%, var(--surface) 55%);
  border-color: rgba(201, 162, 39, 0.25);
}

.stat-label {
  color: var(--text-muted);
  font-size: 13px;
  font-weight: 500;
  line-height: 1.4;
}

.stat-value {
  margin-top: 10px;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
  color: var(--text-primary);
  font-variant-numeric: tabular-nums;
  word-break: break-all;
}

.stat-value--money {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 2px;
  font-size: inherit;
  font-weight: inherit;
}

.stat-value--money .currency {
  font-size: 18px;
  font-weight: 600;
  color: var(--th-gold-500);
  flex-shrink: 0;
}

.stat-value--money .amount {
  font-size: clamp(20px, 2.2vw, 26px);
  font-weight: 700;
  color: var(--th-gold-500);
  line-height: 1.2;
  min-width: 0;
}

.section-row {
  margin-top: 16px;
}

.panel-card {
  border-radius: 12px;
  overflow: hidden;
}

.panel-card :deep(.el-card__body) {
  overflow: hidden;
}

.panel-title {
  font-weight: 600;
  color: var(--text-primary);
}

.todo-desc :deep(.el-descriptions__cell) {
  word-break: break-word;
}

.todo-main {
  font-weight: 600;
  color: #303133;
}

.todo-sub {
  display: block;
  margin-top: 4px;
  color: #909399;
  font-size: 12px;
  line-height: 1.4;
}
</style>
