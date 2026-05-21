<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  getOrderDetailByAdmin,
  getOrderListByAdmin,
} from '../../api/admin'
import type { Order } from '../../api/order'
import { ORDER_STATUS, orderStatusLabel } from '../../constants/order'

const router = useRouter()

const query = reactive({ status: undefined as number | undefined })
const list = ref<Order[]>([])
const total = ref(0)
const loading = ref(false)
const detailVisible = ref(false)
const detail = ref<Order | null>(null)

const load = async () => {
  loading.value = true
  try {
    const res = await getOrderListByAdmin({ pageNum: 1, pageSize: 30, status: query.status })
    list.value = res.data?.records || []
    total.value = res.data?.total ?? list.value.length
  } finally {
    loading.value = false
  }
}

const showDetail = async (orderNo: string) => {
  const res = await getOrderDetailByAdmin(orderNo)
  detail.value = res.data
  detailVisible.value = true
}

const goAfterSaleArbitrate = () => {
  router.push('/admin/aftersales')
}

onMounted(load)
</script>

<template>
  <div class="admin-page th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">订单管理</h1>
      <p class="th-page-subtitle">查看与处理平台订单</p>
    </div>
  <el-card shadow="hover">
    <el-form inline>
      <el-form-item label="状态">
        <el-select v-model="query.status" clearable style="width: 160px">
          <el-option label="待支付" :value="ORDER_STATUS.PENDING_PAY" />
          <el-option label="待发货" :value="ORDER_STATUS.PAID_PENDING_DELIVERY" />
          <el-option label="已发货" :value="ORDER_STATUS.DELIVERED" />
          <el-option label="已完成" :value="ORDER_STATUS.COMPLETED" />
          <el-option label="已取消" :value="ORDER_STATUS.CANCELLED" />
          <el-option label="售后中" :value="ORDER_STATUS.AFTER_SALE" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="load">筛选</el-button></el-form-item>
      <el-form-item>
        <el-button @click="goAfterSaleArbitrate">待仲裁售后</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="list" v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="220" />
      <el-table-column prop="productName" label="商品" min-width="140" />
      <el-table-column prop="price" label="金额" width="100" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">{{ orderStatusLabel(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="buyerId" label="买家 ID" width="120" />
      <el-table-column prop="sellerId" label="卖家 ID" width="120" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="showDetail(row.orderNo)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && list.length === 0" description="暂无订单" class="mt" />
    <p v-else-if="total > 0" class="total-hint">共 {{ total }} 条订单</p>
  </el-card>

  <el-dialog v-model="detailVisible" title="订单详情" width="640px">
    <template v-if="detail">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ detail.productName }}</el-descriptions-item>
        <el-descriptions-item label="商品 ID">{{ detail.productId }}</el-descriptions-item>
        <el-descriptions-item label="金额">￥{{ detail.price }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ orderStatusLabel(detail.status) }}</el-descriptions-item>
        <el-descriptions-item label="买家 ID">{{ detail.buyerId }}</el-descriptions-item>
        <el-descriptions-item label="卖家 ID">{{ detail.sellerId }}</el-descriptions-item>
        <el-descriptions-item v-if="detail.alipayTradeNo" label="支付宝交易号">
          {{ detail.alipayTradeNo }}
        </el-descriptions-item>
        <el-descriptions-item v-if="detail.payTime" label="支付时间">
          {{ detail.payTime }}
        </el-descriptions-item>
        <el-descriptions-item
          v-if="detail.logisticsCompany || detail.logisticsNo"
          label="物流"
        >
          {{ detail.logisticsCompany }} {{ detail.logisticsNo }}
        </el-descriptions-item>
        <el-descriptions-item v-if="detail.deliveryTime" label="发货时间">
          {{ detail.deliveryTime }}
        </el-descriptions-item>
        <el-descriptions-item v-if="detail.finishTime" label="完成时间">
          {{ detail.finishTime }}
        </el-descriptions-item>
        <el-descriptions-item v-if="detail.cancelTime" label="取消时间">
          {{ detail.cancelTime }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detail.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </template>
  </el-dialog>
  </div>
</template>

<style scoped>
.mt {
  margin-top: 16px;
}
.total-hint {
  margin-top: 12px;
  color: #909399;
  font-size: 13px;
}
</style>
