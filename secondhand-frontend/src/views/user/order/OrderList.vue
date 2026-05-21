<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderList, getSellerOrderList, type Order } from '../../../api/order'
import { ORDER_STATUS, orderStatusLabel } from '../../../constants/order'

const router = useRouter()
const route = useRoute()
const active = ref('all')
const list = ref<Order[]>([])
const loading = ref(false)

const isSoldView = computed(() => route.query.role === 'sold')

const pageTitle = computed(() => (isSoldView.value ? '我卖出的' : '我买到的'))

const statusMap: Record<string, number | undefined> = {
  all: undefined,
  pendingPay: ORDER_STATUS.PENDING_PAY,
  pendingDelivery: ORDER_STATUS.PAID_PENDING_DELIVERY,
  delivered: ORDER_STATUS.DELIVERED,
  completed: ORDER_STATUS.COMPLETED,
  cancelled: ORDER_STATUS.CANCELLED,
  aftersale: ORDER_STATUS.AFTER_SALE,
}

const switchRole = (role: string | number | boolean | undefined) => {
  if (role === 'sold') {
    router.replace({ path: '/user/orders', query: { role: 'sold' } })
  } else {
    router.replace({ path: '/user/orders' })
  }
}

const load = async () => {
  loading.value = true
  try {
    const params = { pageNum: 1, pageSize: 20, status: statusMap[active.value] }
    const res = isSoldView.value
      ? await getSellerOrderList(params)
      : await getOrderList(params)
    list.value = res.data?.records || []
  } finally {
    loading.value = false
  }
}

watch(() => route.query.role, () => {
  active.value = 'all'
  load()
})

onMounted(load)
</script>

<template>
  <div class="page th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">我的订单</h1>
      <p class="th-page-subtitle">查看与管理您的买卖订单</p>
    </div>
    <el-card shadow="hover">
      <div class="role-switch">
        <el-radio-group
          :model-value="isSoldView ? 'sold' : 'bought'"
          @update:model-value="switchRole"
        >
          <el-radio-button value="bought">我买到的</el-radio-button>
          <el-radio-button value="sold">我卖出的</el-radio-button>
        </el-radio-group>
        <span class="hint">{{ pageTitle }}</span>
      </div>

      <p v-if="isSoldView" class="tip">
        买家付款后，在「待发货」订单中点击订单，使用「发货并录入物流」填写快递公司与单号。
      </p>

      <el-tabs v-model="active" class="mt" @tab-change="load">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane v-if="!isSoldView" label="待付款" name="pendingPay" />
        <el-tab-pane label="待发货" name="pendingDelivery" />
        <el-tab-pane label="已发货" name="delivered" />
        <el-tab-pane label="已完成" name="completed" />
        <el-tab-pane label="已取消" name="cancelled" />
        <el-tab-pane label="售后" name="aftersale" />
      </el-tabs>

      <el-empty v-if="!loading && list.length === 0" :description="`暂无${pageTitle}订单`" />
      <el-card
        v-for="item in list"
        :key="item.orderNo"
        class="order-item"
        shadow="hover"
        @click="router.push(`/user/orders/${item.orderNo}`)"
      >
        <div class="row">
          <span>{{ item.productName }}</span>
          <span class="price">￥{{ item.price }}</span>
        </div>
        <div class="sub">
          <span>订单号：{{ item.orderNo }}</span>
          <el-space>
            <el-button
              v-if="!isSoldView && item.status === ORDER_STATUS.COMPLETED"
              size="small"
              type="warning"
              @click.stop="router.push(`/user/orders/${item.orderNo}?review=1`)"
            >
              去评价
            </el-button>
            <el-tag
              v-if="isSoldView && item.status === ORDER_STATUS.PAID_PENDING_DELIVERY"
              size="small"
              type="warning"
            >
              待你发货
            </el-tag>
            <el-tag size="small" type="info">{{ orderStatusLabel(item.status) }}</el-tag>
          </el-space>
        </div>
      </el-card>
    </el-card>
  </div>
</template>

<style scoped>
.role-switch {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.hint {
  color: var(--text-secondary);
  font-size: 14px;
}

.tip {
  margin: 12px 0 0;
  padding: 10px 14px;
  background: rgba(26, 58, 92, 0.06);
  border-radius: var(--card-radius-sm);
  border-left: 3px solid var(--th-navy-600);
  color: var(--th-navy-700);
  font-size: 13px;
  line-height: 1.5;
}

.mt {
  margin-top: 12px;
}

.order-item {
  margin-bottom: 12px;
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.order-item:hover {
  transform: translateX(4px);
}

.row {
  display: flex;
  justify-content: space-between;
  font-weight: 600;
  color: var(--text-primary);
}

.sub {
  margin-top: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: var(--text-muted);
  font-size: 13px;
}

.price {
  color: var(--theme-danger);
  font-weight: 700;
}
</style>
