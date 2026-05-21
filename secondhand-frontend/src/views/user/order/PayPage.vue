<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createAlipayLink, mockPayOrder } from '../../../api/order'

const route = useRoute()
const router = useRouter()
const orderNo = computed(() => (route.query.orderNo as string) || '')
const payUrl = ref('')
const loading = ref(false)
const paying = ref(false)

const loadPayLink = async () => {
  if (!orderNo.value) return
  loading.value = true
  try {
    const res = await createAlipayLink(orderNo.value)
    payUrl.value = res.data || ''
  } finally {
    loading.value = false
  }
}

const mockPay = async () => {
  if (!orderNo.value) return
  paying.value = true
  try {
    await mockPayOrder(orderNo.value)
    ElMessage.success('支付成功')
    await router.replace(`/user/orders/${orderNo.value}`)
  } finally {
    paying.value = false
  }
}

onMounted(loadPayLink)
</script>

<template>
  <div class="th-page" v-loading="loading">
    <div class="th-page-header">
      <h1 class="th-page-title">订单支付</h1>
      <p class="th-page-subtitle">安全便捷的 TradeHub 支付</p>
    </div>
    <el-card shadow="hover" class="pay-card">
      <p>订单号：{{ orderNo || '-' }}</p>
      <el-link v-if="payUrl" :href="payUrl" type="primary" target="_blank">打开支付宝支付链接</el-link>
      <el-empty v-else description="暂无支付链接" />
      <div class="mt">
        <el-button type="success" :loading="paying" @click="mockPay">模拟支付回调</el-button>
        <el-button @click="router.push(`/user/orders/${orderNo}`)">查看订单</el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.pay-card {
  max-width: 560px;
  margin: 0 auto;
}

.pay-card p {
  font-size: 15px;
  color: var(--text-secondary);
  margin: 0 0 12px;
}

.mt {
  margin-top: 20px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
