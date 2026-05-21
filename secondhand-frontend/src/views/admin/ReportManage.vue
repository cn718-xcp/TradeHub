<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  auditProductReportByAdmin,
  auditReviewByAdmin,
  getPendingProductReportsByAdmin,
  getViolationReviewsByAdmin,
} from '../../api/admin'
import type { ProductReport } from '../../api/product'
import type { ReviewReport } from '../../api/interaction'
import { REVIEW_REPORT_STATUS, reviewReportTypeLabel } from '../../constants/interaction'
import { PRODUCT_REPORT_STATUS, productReportTypeLabel } from '../../constants/product'
import { useAuthStore } from '../../stores/auth'

const authStore = useAuthStore()
const activeTab = ref('product')
const productReports = ref<ProductReport[]>([])
const reviewReports = ref<ReviewReport[]>([])
const loading = ref(false)

const handlerId = () => authStore.adminInfo?.id || '1'

const load = async () => {
  loading.value = true
  try {
    const [productRes, reviewRes] = await Promise.all([
      getPendingProductReportsByAdmin({ pageNum: 1, pageSize: 50 }),
      getViolationReviewsByAdmin({ pageNum: 1, pageSize: 50 }),
    ])
    productReports.value = productRes.data || []
    reviewReports.value = reviewRes.data || []
  } catch {
    ElMessage.error('加载举报列表失败，请确认管理服务与互动服务已启动')
  } finally {
    loading.value = false
  }
}

const processProduct = async (row: ProductReport, ignore = false) => {
  try {
    await auditProductReportByAdmin({
      ...row,
      status: ignore ? PRODUCT_REPORT_STATUS.IGNORED : PRODUCT_REPORT_STATUS.HANDLED,
      handleResult: ignore ? '已忽略' : '举报属实，已下架商品',
      handlerId: handlerId(),
    })
    ElMessage.success(ignore ? '已忽略举报' : '已处理并下架商品')
    await load()
  } catch {
    /* 全局拦截器已提示 */
  }
}

const processReview = async (row: ReviewReport, ignore = false) => {
  try {
    await auditReviewByAdmin({
      ...row,
      status: ignore ? REVIEW_REPORT_STATUS.IGNORED : REVIEW_REPORT_STATUS.HANDLED,
      handleResult: ignore ? '已忽略' : '举报属实，已删除评价',
      handlerId: handlerId(),
    })
    ElMessage.success(ignore ? '已忽略举报' : '已处理并删除评价')
    await load()
  } catch {
    /* 全局拦截器已提示 */
  }
}

onMounted(load)
</script>

<template>
  <div class="admin-page th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">举报管理</h1>
      <p class="th-page-subtitle">处理商品与评价举报</p>
    </div>
  <el-card shadow="hover">
    <el-tabs v-model="activeTab" @tab-change="load">
      <el-tab-pane :label="`商品举报（${productReports.length}）`" name="product">
        <el-table :data="productReports" v-loading="loading" empty-text="暂无待处理商品举报">
          <el-table-column prop="id" label="举报ID" width="90" />
          <el-table-column prop="productId" label="商品ID" width="110" />
          <el-table-column prop="productTitle" label="商品标题" min-width="160" show-overflow-tooltip />
          <el-table-column label="举报类型" width="100">
            <template #default="{ row }">{{ productReportTypeLabel(row.reportType) }}</template>
          </el-table-column>
          <el-table-column prop="reason" label="举报原因" min-width="180" show-overflow-tooltip />
          <el-table-column prop="createTime" label="举报时间" width="170" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="processProduct(row)">通过</el-button>
              <el-button size="small" @click="processProduct(row, true)">忽略</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane :label="`评价举报（${reviewReports.length}）`" name="review">
        <el-table :data="reviewReports" v-loading="loading" empty-text="暂无待处理评价举报">
          <el-table-column prop="id" label="举报ID" width="90" />
          <el-table-column prop="reviewId" label="评价ID" min-width="140" show-overflow-tooltip />
          <el-table-column label="举报类型" width="100">
            <template #default="{ row }">{{ reviewReportTypeLabel(row.reportType) }}</template>
          </el-table-column>
          <el-table-column prop="reason" label="举报原因" min-width="180" show-overflow-tooltip />
          <el-table-column prop="createTime" label="举报时间" width="170" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="processReview(row)">通过</el-button>
              <el-button size="small" @click="processReview(row, true)">忽略</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
  </div>
</template>
