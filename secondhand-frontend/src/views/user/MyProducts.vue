<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  deleteProduct,
  getMyProducts,
  updateProductStatus,
  type Product,
} from '../../api/product'
import {
  isProductAuditPending,
  isProductAuditRejected,
  PRODUCT_AUDIT_STATUS_LABEL,
  PRODUCT_SHELF_STATUS,
  PRODUCT_STATUS,
  PRODUCT_STATUS_LABEL,
} from '../../constants/product'

const router = useRouter()
const route = useRoute()

const MY_PRODUCT_TABS = ['all', 'pending', 'onSale', 'offSale'] as const
type MyProductTab = (typeof MY_PRODUCT_TABS)[number]

const resolveTab = (tab: unknown): MyProductTab =>
  typeof tab === 'string' && MY_PRODUCT_TABS.includes(tab as MyProductTab)
    ? (tab as MyProductTab)
    : 'all'

const active = ref<MyProductTab>(resolveTab(route.query.tab))
const loading = ref(false)
const list = ref<Product[]>([])

const statusFilter: Record<string, number | undefined> = {
  all: undefined,
  pending: PRODUCT_STATUS.PENDING,
  onSale: PRODUCT_STATUS.ON_SALE,
  offSale: PRODUCT_STATUS.OFF_SALE,
}

const statusLabel = (value?: number) =>
  value != null ? PRODUCT_STATUS_LABEL[value] || String(value) : '-'

const auditLabel = (row: Product) => {
  const base =
    row.auditStatus != null
      ? PRODUCT_AUDIT_STATUS_LABEL[row.auditStatus] || String(row.auditStatus)
      : '-'
  if (isProductAuditRejected(row.auditStatus, row.status) && row.rejectReason) {
    return `${base}：${row.rejectReason}`
  }
  if (row.auditStatus === 2 && row.status === 0 && row.rejectReason) {
    return `${base}（AI意见：${row.rejectReason}）`
  }
  return base
}

const load = async () => {
  loading.value = true
  try {
    const res = await getMyProducts(statusFilter[active.value])
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

/** 与后端 updateStatus 一致：仅已上架/已下架可操作；审核中不展示上架按钮 */
const canToggleShelf = (row: Product) => {
  if (row.status === PRODUCT_STATUS.ON_SALE) return true
  if (row.status === PRODUCT_STATUS.OFF_SALE) {
    return !isProductAuditPending(row.auditStatus, row.status)
  }
  return false
}

const shelfActionLabel = (row: Product) => {
  if (row.status === PRODUCT_STATUS.ON_SALE) return '下架'
  if (isProductAuditRejected(row.auditStatus, row.status)) return '重新提交审核'
  return '上架'
}

const switchToPendingTab = async () => {
  active.value = 'pending'
  await router.replace({ path: route.path, query: { ...route.query, tab: 'pending' } })
}

const toggleShelf = async (row: Product) => {
  if (!row.id) return

  const isRelist = row.status === PRODUCT_STATUS.OFF_SALE
  const needsReaudit = isRelist && isProductAuditRejected(row.auditStatus, row.status)
  const nextStatus =
    row.status === PRODUCT_STATUS.ON_SALE ? PRODUCT_SHELF_STATUS.OFF_SALE : PRODUCT_SHELF_STATUS.ON_SALE

  try {
    await updateProductStatus(row.id, nextStatus)
  } catch {
    // 业务错误（审核中、状态异常等）由 request 拦截器统一提示
    return
  }

  if (needsReaudit) {
    ElMessage.success('已提交审核，审核通过后将自动上架')
    await switchToPendingTab()
  } else {
    ElMessage.success(nextStatus === PRODUCT_SHELF_STATUS.ON_SALE ? '已上架' : '已下架')
  }
  await load()
}

const handleDelete = async (row: Product) => {
  if (!row.id) return
  await ElMessageBox.confirm('确定删除该商品吗？', '提示', { type: 'warning' })
  await deleteProduct(row.id)
  ElMessage.success('已删除')
  await load()
}

watch(
  () => route.query.tab,
  (tab) => {
    const next = resolveTab(tab)
    if (next === active.value) return
    active.value = next
    load()
  },
)

watch(active, (tab) => {
  if (route.query.tab === tab) return
  router.replace({ path: route.path, query: { ...route.query, tab } })
})

onMounted(load)
</script>

<template>
  <div class="th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">我发布的商品</h1>
      <p class="th-page-subtitle">管理您发布的闲置商品</p>
    </div>
    <el-card shadow="hover">
      <template #header>
        <div class="header">
          <span>我发布的商品</span>
          <el-button type="primary" @click="router.push('/user/publish')">发布闲置</el-button>
        </div>
      </template>

      <el-tabs v-model="active" @tab-change="load">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待审核" name="pending" />
        <el-tab-pane label="已上架" name="onSale" />
        <el-tab-pane label="已下架" name="offSale" />
      </el-tabs>

      <el-empty v-if="!loading && list.length === 0" description="暂无发布商品" />
      <el-table v-else :data="list" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column label="审核状态" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ auditLabel(row) }}</template>
        </el-table-column>
        <el-table-column label="上架状态" width="100">
          <template #default="{ row }">{{ statusLabel(row.status) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-space>
              <el-button
                v-if="canToggleShelf(row)"
                size="small"
                @click="toggleShelf(row)"
              >
                {{ shelfActionLabel(row) }}
              </el-button>
              <el-tooltip
                v-else-if="row.status === PRODUCT_STATUS.OFF_SALE && isProductAuditPending(row.auditStatus, row.status)"
                content="商品正在审核或人工复核中，请耐心等待"
              >
                <el-button size="small" disabled>审核中</el-button>
              </el-tooltip>
              <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
