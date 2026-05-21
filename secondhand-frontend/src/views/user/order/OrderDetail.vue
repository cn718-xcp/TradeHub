<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  applyAfterSale,
  cancelOrder,
  confirmOrder,
  getAfterSaleByOrderNo,
  getLogisticsTrack,
  getOrderDetail,
  inputLogistics,
  processAfterSaleBySeller,
  type AfterSale,
  type LogisticsTrack,
  type Order,
} from '../../../api/order'
import { getReviewList, publishReview } from '../../../api/interaction'
import {
  AFTER_SALE_STATUS_LABEL,
  AFTER_SALE_TYPE_LABEL,
  AFTER_SALE_TYPE,
  ORDER_STATUS,
  SELLER_AFTER_SALE_RESULT,
  orderStatusLabel,
} from '../../../constants/order'
import { fitsJavaLong, sameId, toIdString } from '../../../utils/id'
import { useAuthStore } from '../../../stores/auth'
import { useUserDisplayName } from '../../../composables/useUserDisplayName'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const { displayName, prefetch } = useUserDisplayName()
const order = ref<Order>()
const afterSale = ref<AfterSale | null>(null)
const logistics = ref<LogisticsTrack>()
const loading = ref(false)

const rejectForm = reactive({
  show: false,
  rejectReason: '',
})

const afterSaleForm = reactive({
  show: false,
  type: AFTER_SALE_TYPE.REFUND_ONLY,
  refundAmount: 0,
  reason: '',
  description: '',
})

const logisticsForm = reactive({
  show: false,
  logisticsNo: '',
  logisticsCompany: '',
})

const reviewForm = reactive({
  show: false,
  productScore: 5,
  serviceScore: 5,
  logisticsScore: 5,
  content: '',
})

const orderReviewed = ref(false)
const reviewSubmitting = ref(false)

const orderNo = route.params.orderNo as string
const myUserId = computed(() => authStore.userInfo?.id)
const isBuyer = computed(
  () => myUserId.value != null && sameId(order.value?.buyerId, myUserId.value),
)
const isSeller = computed(
  () => myUserId.value != null && sameId(order.value?.sellerId, myUserId.value),
)

const hasLogisticsInfo = computed(() => {
  const o = order.value
  const l = logistics.value
  return Boolean(
    l?.logisticsNo?.trim() ||
      l?.logisticsCompany?.trim() ||
      o?.logisticsNo?.trim() ||
      o?.logisticsCompany?.trim(),
  )
})

/** 待支付/待发货且未录入物流时，轨迹表通常不存在，无需请求 */
const isAfterSaleOrder = computed(() => order.value?.status === ORDER_STATUS.AFTER_SALE)

/** 卖家可处理：售后单状态为待处理(0) */
const canSellerProcessAfterSale = computed(
  () => isSeller.value && afterSale.value?.status === 0,
)

const canReview = computed(
  () => isBuyer.value && order.value?.status === ORDER_STATUS.COMPLETED && !orderReviewed.value,
)

const shouldFetchLogistics = (o: Order | undefined) => {
  if (!o) return false
  if (o.logisticsNo?.trim() || o.logisticsCompany?.trim()) return true
  return (
    o.status === ORDER_STATUS.DELIVERED ||
    o.status === ORDER_STATUS.COMPLETED ||
    o.status === ORDER_STATUS.AFTER_SALE
  )
}

const checkOrderReviewed = async (o: Order | undefined) => {
  orderReviewed.value = false
  if (!o?.productId || o.status !== ORDER_STATUS.COMPLETED) return
  const orderIdStr = toIdString(o.id)
  if (!orderIdStr) return
  try {
    const res = await getReviewList(o.productId)
    const reviews = res.data || []
    orderReviewed.value = reviews.some((item) => sameId(item.orderId, orderIdStr))
  } catch {
    orderReviewed.value = false
  }
}

const openReview = () => {
  reviewForm.productScore = 5
  reviewForm.serviceScore = 5
  reviewForm.logisticsScore = 5
  reviewForm.content = ''
  reviewForm.show = true
}

const load = async () => {
  loading.value = true
  try {
    const orderRes = await getOrderDetail(orderNo)
    order.value = orderRes.data
    afterSaleForm.refundAmount = order.value?.price || 0

    if (order.value) {
      await prefetch([order.value.buyerId, order.value.sellerId])
    }

    await checkOrderReviewed(order.value)

    afterSale.value = null
    if (order.value?.status === ORDER_STATUS.AFTER_SALE) {
      try {
        const afterSaleRes = await getAfterSaleByOrderNo(orderNo)
        afterSale.value = afterSaleRes.data ?? null
      } catch {
        afterSale.value = null
      }
    }

    logistics.value = undefined
    if (shouldFetchLogistics(order.value)) {
      try {
        const logisticsRes = await getLogisticsTrack(orderNo)
        logistics.value = logisticsRes.data
      } catch {
        logistics.value = undefined
      }
    }
  } finally {
    loading.value = false
  }

  if (route.query.review === '1' && canReview.value) {
    await nextTick()
    openReview()
    router.replace({ path: route.path })
  }
}

const submitReview = async () => {
  const o = order.value
  if (!o) return
  const content = reviewForm.content.trim()
  if (!content) {
    ElMessage.warning('请填写评价内容')
    return
  }
  const productId = toIdString(o.productId)
  const orderId = toIdString(o.id)
  if (!productId || !orderId) {
    ElMessage.warning('订单信息异常，请刷新后重试')
    return
  }
  reviewSubmitting.value = true
  try {
    await publishReview({
      productId,
      orderId,
      productScore: reviewForm.productScore,
      serviceScore: reviewForm.serviceScore,
      logisticsScore: reviewForm.logisticsScore,
      content,
    })
    ElMessage.success('评价已提交，可在商品详情页查看')
    reviewForm.show = false
    orderReviewed.value = true
  } finally {
    reviewSubmitting.value = false
  }
}

const handleCancel = async () => {
  await ElMessageBox.confirm('确定取消该订单吗？', '取消订单', { type: 'warning' })
  await cancelOrder(orderNo)
  ElMessage.success('订单已取消')
  await load()
}

const goPay = () => {
  router.push(`/user/pay?orderNo=${orderNo}`)
}

const handleConfirm = async () => {
  await confirmOrder(orderNo)
  ElMessage.success('确认收货成功')
  await load()
}

const submitLogistics = async () => {
  if (!logisticsForm.logisticsNo.trim() || !logisticsForm.logisticsCompany.trim()) {
    ElMessage.warning('请填写物流公司与单号')
    return
  }
  await inputLogistics(orderNo, {
    logisticsNo: logisticsForm.logisticsNo.trim(),
    logisticsCompany: logisticsForm.logisticsCompany.trim(),
  })
  ElMessage.success('发货成功，物流信息已录入')
  logisticsForm.show = false
  await load()
}

const processAfterSaleAsSeller = async (processResult: 1 | 2, rejectReason?: string) => {
  const idStr = toIdString(afterSale.value?.id)
  if (!idStr || !fitsJavaLong(idStr)) {
    ElMessage.warning('售后信息异常，请刷新后重试')
    return
  }
  await processAfterSaleBySeller(idStr, {
    processResult,
    rejectReason: rejectReason?.trim() || undefined,
  })
}

const handleAgreeAfterSale = async () => {
  await ElMessageBox.confirm('确定同意该售后申请吗？仅退款将自动完成退款。', '同意售后', {
    type: 'info',
  })
  await processAfterSaleAsSeller(SELLER_AFTER_SALE_RESULT.AGREE)
  ElMessage.success('已同意售后申请')
  await load()
}

const submitRejectAfterSale = async () => {
  const reason = rejectForm.rejectReason.trim()
  if (!reason) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  await processAfterSaleAsSeller(SELLER_AFTER_SALE_RESULT.REJECT, reason)
  ElMessage.success('已拒绝售后，将进入平台仲裁')
  rejectForm.show = false
  rejectForm.rejectReason = ''
  await load()
}

const submitAfterSale = async () => {
  if (!afterSaleForm.reason.trim()) {
    ElMessage.warning('请填写申请原因')
    return
  }
  await applyAfterSale({
    orderNo,
    type: afterSaleForm.type,
    refundAmount: afterSaleForm.refundAmount || order.value?.price || 0,
    reason: afterSaleForm.reason.trim(),
    description: afterSaleForm.description.trim() || undefined,
  })
  ElMessage.success('售后申请已提交')
  afterSaleForm.show = false
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page th-page" v-loading="loading">
    <div class="th-page-header">
      <h1 class="th-page-title">订单详情</h1>
      <p class="th-page-subtitle">查看订单状态与操作</p>
    </div>
    <el-card shadow="hover">
      <div class="role-tags">
        <el-tag v-if="isBuyer" type="primary">我是买家</el-tag>
        <el-tag v-if="isSeller" type="success">我是卖家</el-tag>
      </div>
      <p>订单号：{{ order?.orderNo }}</p>
      <p>商品：{{ order?.productName }}</p>
      <p>金额：￥{{ order?.price }}</p>
      <p>状态：{{ orderStatusLabel(order?.status) }}</p>
      <p class="muted">
        买家：{{ order?.buyerId ? displayName(order.buyerId) : '-' }} · 卖家：{{
          order?.sellerId ? displayName(order.sellerId) : '-'
        }}
      </p>
      <p v-if="order?.logisticsCompany">物流：{{ order.logisticsCompany }} {{ order.logisticsNo }}</p>
      <el-alert
        v-if="isSeller && order?.status === ORDER_STATUS.PAID_PENDING_DELIVERY"
        type="info"
        :closable="false"
        show-icon
        class="seller-tip"
        title="买家已付款，请填写物流并发货"
        description="点击下方「发货并录入物流」按钮，填写快递公司与单号后即可发货。"
      />
    </el-card>

    <el-card v-if="isAfterSaleOrder && afterSale" header="售后信息" class="mt">
      <p>售后 ID：{{ afterSale.id }}</p>
      <p>
        类型：{{ AFTER_SALE_TYPE_LABEL[afterSale.type] ?? afterSale.type }} · 申请退款：￥{{
          afterSale.refundAmount
        }}
      </p>
      <p>状态：{{ AFTER_SALE_STATUS_LABEL[afterSale.status] ?? afterSale.status }}</p>
      <p>申请原因：{{ afterSale.reason }}</p>
      <p v-if="afterSale.description">说明：{{ afterSale.description }}</p>
      <p v-if="afterSale.rejectReason">拒绝原因：{{ afterSale.rejectReason }}</p>
      <el-alert
        v-if="canSellerProcessAfterSale"
        type="warning"
        :closable="false"
        show-icon
        class="seller-tip"
        title="买家已申请售后，请处理"
        description="同意将按规则退款；拒绝需填写原因，并进入管理端仲裁。"
      />
    </el-card>

    <el-card header="物流轨迹" class="mt">
      <template v-if="shouldFetchLogistics(order)">
        <el-alert
          v-if="!hasLogisticsInfo"
          type="warning"
          :closable="false"
          show-icon
          class="logistics-alert"
          title="订单已发货/完成，但系统中没有物流单号与轨迹记录"
          description="常见原因：卖家只点了「确认发货」而未录入物流。请卖家在待发货时通过「发货并录入物流」操作；历史订单需在后端补数据或重新录入。"
        />
        <template v-else>
          <p>物流公司：{{ logistics?.logisticsCompany || order?.logisticsCompany }}</p>
          <p>物流单号：{{ logistics?.logisticsNo || order?.logisticsNo }}</p>
          <p>最新状态：{{ logistics?.latestStatus || '-' }}</p>
          <p>最新位置：{{ logistics?.latestLocation || '-' }}</p>
        </template>
      </template>
      <el-empty v-else description="卖家发货并录入物流后可查看轨迹" :image-size="64" />
    </el-card>

    <el-alert
      v-if="isBuyer && order?.status === ORDER_STATUS.COMPLETED && orderReviewed"
      class="mt"
      type="success"
      :closable="false"
      show-icon
      title="您已评价该订单"
      description="评价会展示在对应商品详情页的评价列表中。"
    />

    <el-space wrap class="mt">
      <template v-if="isBuyer">
        <el-button
          v-if="order?.status === ORDER_STATUS.PENDING_PAY"
          type="primary"
          @click="goPay"
        >
          去支付
        </el-button>
        <el-button
          v-if="order?.status === ORDER_STATUS.PENDING_PAY"
          @click="handleCancel"
        >
          取消订单
        </el-button>
        <el-button
          v-if="order?.status === ORDER_STATUS.DELIVERED"
          type="success"
          @click="handleConfirm"
        >
          确认收货
        </el-button>
        <el-button
          v-if="order?.status === ORDER_STATUS.DELIVERED || order?.status === ORDER_STATUS.COMPLETED"
          @click="afterSaleForm.show = true"
        >
          申请售后
        </el-button>
        <el-button v-if="canReview" type="warning" @click="openReview">评价商品</el-button>
      </template>

      <template v-if="isSeller">
        <el-button
          v-if="order?.status === ORDER_STATUS.PAID_PENDING_DELIVERY"
          type="primary"
          @click="logisticsForm.show = true"
        >
          发货并录入物流
        </el-button>
        <el-button v-if="canSellerProcessAfterSale" type="success" @click="handleAgreeAfterSale">
          同意售后
        </el-button>
        <el-button v-if="canSellerProcessAfterSale" type="danger" @click="rejectForm.show = true">
          拒绝售后
        </el-button>
      </template>
    </el-space>

    <el-dialog v-model="logisticsForm.show" title="发货并录入物流" width="420px">
      <el-form label-width="90px">
        <el-form-item label="物流公司">
          <el-input v-model="logisticsForm.logisticsCompany" placeholder="如：顺丰速运" />
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="logisticsForm.logisticsNo" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="logisticsForm.show = false">取消</el-button>
        <el-button type="primary" @click="submitLogistics">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectForm.show" title="拒绝售后" width="420px">
      <el-form label-width="90px">
        <el-form-item label="拒绝原因" required>
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            :rows="4"
            placeholder="请说明拒绝理由，提交后将由平台仲裁"
            maxlength="300"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectForm.show = false">取消</el-button>
        <el-button type="danger" @click="submitRejectAfterSale">确认拒绝</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewForm.show" title="评价商品" width="480px" :close-on-click-modal="false">
      <p class="review-product">{{ order?.productName }}</p>
      <el-form label-width="90px">
        <el-form-item label="商品评分">
          <el-rate v-model="reviewForm.productScore" />
        </el-form-item>
        <el-form-item label="服务评分">
          <el-rate v-model="reviewForm.serviceScore" />
        </el-form-item>
        <el-form-item label="物流评分">
          <el-rate v-model="reviewForm.logisticsScore" />
        </el-form-item>
        <el-form-item label="评价内容" required>
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            placeholder="分享您的购买体验"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewForm.show = false">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitting" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="afterSaleForm.show" title="申请售后" width="420px">
      <el-form label-width="90px">
        <el-form-item label="售后类型">
          <el-select v-model="afterSaleForm.type" style="width: 100%">
            <el-option label="仅退款" :value="AFTER_SALE_TYPE.REFUND_ONLY" />
            <el-option label="退货退款" :value="AFTER_SALE_TYPE.RETURN_REFUND" />
          </el-select>
        </el-form-item>
        <el-form-item label="退款金额">
          <el-input-number v-model="afterSaleForm.refundAmount" :min="0" :max="order?.price" />
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="afterSaleForm.reason" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="afterSaleForm.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="afterSaleForm.show = false">取消</el-button>
        <el-button type="primary" @click="submitAfterSale">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.mt {
  margin-top: 16px;
}
.logistics-alert {
  margin-bottom: 12px;
}
.role-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}
.muted {
  color: var(--text-muted);
  font-size: 13px;
}
.seller-tip {
  margin-top: 12px;
}
.review-product {
  margin: 0 0 16px;
  font-weight: 600;
  color: var(--text-primary);
}
</style>
