<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProductDetail, reportProduct, type Product } from '../../api/product'
import { PRODUCT_REPORT_TYPE, PRODUCT_REPORT_TYPE_OPTIONS } from '../../constants/product'
import {
  addFavorite,
  deleteReview,
  getChatSessions,
  getReviewList,
  replyReview,
  reportReview,
  sendChatMessage,
  type Review,
} from '../../api/interaction'
import { REVIEW_REPORT_TYPE, REVIEW_REPORT_TYPE_OPTIONS } from '../../constants/interaction'
import { useAuthStore } from '../../stores/auth'
import { createOrder } from '../../api/order'
import { parseRouteId, sameId } from '../../utils/id'
import type { EntityId } from '../../types/id'
import { useUserDisplayName } from '../../composables/useUserDisplayName'
import UserAvatar from '../../components/UserAvatar.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const { displayName, prefetch } = useUserDisplayName()
const product = ref<Product>({})
const reviews = ref<Review[]>([])
const loading = ref(false)
const reportVisible = ref(false)
const reportForm = ref({ reportType: PRODUCT_REPORT_TYPE.OTHER, reason: '' })
const reviewReportVisible = ref(false)
const reviewReportTarget = ref<Review | null>(null)
const reviewReportForm = ref({ reportType: REVIEW_REPORT_TYPE.OTHER, reason: '' })
const replyVisible = ref(false)
const replyTarget = ref<Review | null>(null)
const replyContent = ref('')
const replySubmitting = ref(false)

const productId = computed(() => parseRouteId(route.params.id))
const myUserId = computed(() => authStore.userInfo?.id)
const isSeller = computed(
  () => myUserId.value != null && sameId(product.value.sellerId, myUserId.value),
)
const topLevelReviews = computed(() => reviews.value.filter((item) => !item.parentId))
const repliesByParent = computed(() => {
  const map = new Map<string, Review[]>()
  for (const item of reviews.value) {
    const parentKey = item.parentId
    if (!parentKey || !item.id) continue
    const bucket = map.get(parentKey) ?? []
    bucket.push(item)
    map.set(parentKey, bucket)
  }
  return map
})
const imageList = computed(() => (product.value.coverImage ? [product.value.coverImage] : ['https://picsum.photos/900/500']))

const loadData = async () => {
  if (productId.value === null) {
    ElMessage.error('商品 ID 无效')
    await router.replace('/user')
    return
  }

  loading.value = true
  try {
    const [detailRes, reviewRes] = await Promise.all([
      getProductDetail(productId.value),
      getReviewList(productId.value),
    ])
    product.value = detailRes.data || {}
    reviews.value = reviewRes.data || []
    await prefetch([
      product.value.sellerId,
      ...reviews.value.map((item) => item.userId),
    ])
  } finally {
    loading.value = false
  }
}

const handleFavorite = async () => {
  if (productId.value === null) return
  await addFavorite(productId.value)
  ElMessage.success('已收藏')
}

const resolveChatSessionId = async (sellerId: EntityId) => {
  const myId = authStore.userInfo?.id
  const res = await getChatSessions()
  const sessions = res.data || []
  const existing = sessions.find(
    (item) =>
      (sameId(item.user1Id, sellerId) || sameId(item.user2Id, sellerId)) &&
      (myId == null || sameId(item.user1Id, myId) || sameId(item.user2Id, myId)),
  )
  return existing?.id
}

const handleChat = async () => {
  const sellerId = product.value.sellerId
  if (!sellerId) {
    ElMessage.warning('无法获取卖家信息')
    return
  }

  const sessionId = await resolveChatSessionId(sellerId)
  await sendChatMessage({
    ...(sessionId != null ? { sessionId } : {}),
    receiverId: sellerId,
    content: `你好，我对“${product.value.title}”感兴趣`,
    type: 'TEXT',
  })
  ElMessage.success('私信已发送')
}

const handleBuy = async () => {
  if (productId.value === null) return
  const res = await createOrder(productId.value)
  const orderNo = res.data
  if (!orderNo) return
  await router.push(`/user/pay?orderNo=${orderNo}`)
}

const submitReport = async () => {
  if (productId.value === null) return
  if (!reportForm.value.reason.trim()) {
    ElMessage.warning('请填写举报原因')
    return
  }
  await reportProduct({
    productId: productId.value,
    reportType: reportForm.value.reportType,
    reason: reportForm.value.reason.trim(),
  })
  ElMessage.success('举报已提交')
  reportVisible.value = false
  reportForm.value = { reportType: PRODUCT_REPORT_TYPE.OTHER, reason: '' }
}

const openReviewReport = (review: Review) => {
  if (!review.id) {
    ElMessage.warning('评价信息无效')
    return
  }
  reviewReportTarget.value = review
  reviewReportForm.value = { reportType: REVIEW_REPORT_TYPE.OTHER, reason: '' }
  reviewReportVisible.value = true
}

const submitReviewReport = async () => {
  const review = reviewReportTarget.value
  if (!review?.id) return
  if (!reviewReportForm.value.reason.trim()) {
    ElMessage.warning('请填写举报原因')
    return
  }
  await reportReview({
    reviewId: review.id,
    reportType: reviewReportForm.value.reportType,
    reason: reviewReportForm.value.reason.trim(),
  })
  ElMessage.success('评价举报已提交')
  reviewReportVisible.value = false
  reviewReportTarget.value = null
}

const getReplies = (parentId: string) => repliesByParent.value.get(parentId) ?? []

const hasSellerReply = (review: Review) => {
  const sellerId = product.value.sellerId
  if (!sellerId || !review.id) return false
  return getReplies(review.id).some((item) => sameId(item.userId, sellerId))
}

const canReplyReview = (review: Review) =>
  isSeller.value && !!review.id && !hasSellerReply(review)

const canDeleteReview = (review: Review) =>
  myUserId.value != null && sameId(review.userId, myUserId.value)

const openReply = (review: Review) => {
  if (!review.id) {
    ElMessage.warning('评价信息无效')
    return
  }
  replyTarget.value = review
  replyContent.value = ''
  replyVisible.value = true
}

const submitReply = async () => {
  const target = replyTarget.value
  const pid = productId.value
  if (!target?.id || pid === null) return
  const content = replyContent.value.trim()
  if (!content) {
    ElMessage.warning('请填写回复内容')
    return
  }
  replySubmitting.value = true
  try {
    await replyReview({
      parentId: target.id,
      productId: pid,
      content,
    })
    ElMessage.success('回复已发布')
    replyVisible.value = false
    replyTarget.value = null
    await loadData()
  } finally {
    replySubmitting.value = false
  }
}

const handleDeleteReview = async (review: Review) => {
  if (!review.id) {
    ElMessage.warning('评价信息无效')
    return
  }
  try {
    await ElMessageBox.confirm('确定删除该评价吗？删除后不可恢复。', '删除评价', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  await deleteReview(review.id)
  ElMessage.success('评价已删除')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="detail th-page" v-loading="loading">
    <el-carousel height="360px" class="carousel">
      <el-carousel-item v-for="(img, idx) in imageList" :key="idx">
        <img class="banner" :src="img" alt="img" />
      </el-carousel-item>
    </el-carousel>

    <el-card class="block">
      <h2 class="product-title">{{ product.title || '商品标题' }}</h2>
      <div class="price-row">
        <span class="price">￥{{ product.price ?? 0 }}</span>
        <span class="origin">￥{{ product.originalPrice ?? 0 }}</span>
      </div>
      <p class="product-meta">浏览量：{{ product.viewCount ?? 0 }} | 发布时间：{{ product.createTime || '-' }}</p>
    </el-card>

    <el-card class="block">
      <div class="seller">
        <UserAvatar :user-id="product.sellerId" :size="48" />
        <div>
          <div class="seller-name">卖家 {{ product.sellerId ? displayName(product.sellerId) : '-' }}</div>
          <div class="seller-sub">诚信卖家，欢迎咨询</div>
        </div>
        <el-button @click="handleChat">私信</el-button>
      </div>
    </el-card>

    <el-card class="block" header="商品描述">
      <p class="product-desc">{{ product.description || '暂无描述' }}</p>
    </el-card>

    <el-card class="block" header="评价列表">
      <el-empty v-if="topLevelReviews.length === 0" description="暂无评价" />
      <div v-for="item in topLevelReviews" :key="item.id" class="review-item">
        <div class="review-top">
          <div class="review-user">
            <UserAvatar :user-id="item.userId" :size="32" />
            <span>{{ displayName(item.userId) }}</span>
            <span v-if="item.createTime" class="review-time">{{ item.createTime }}</span>
          </div>
          <div class="review-actions">
            <el-rate :model-value="item.productScore || 5" disabled />
            <el-button v-if="canReplyReview(item)" link type="primary" @click="openReply(item)">
              回复
            </el-button>
            <el-button v-if="canDeleteReview(item)" link type="danger" @click="handleDeleteReview(item)">
              删除
            </el-button>
            <el-button link type="danger" @click="openReviewReport(item)">举报评价</el-button>
          </div>
        </div>
        <p class="review-content">{{ item.content }}</p>
        <div
          v-for="reply in getReplies(item.id!)"
          :key="reply.id"
          class="review-reply"
        >
          <div class="review-top">
            <div class="review-user">
              <UserAvatar :user-id="reply.userId" :size="28" />
              <span class="reply-label">
                {{ sameId(reply.userId, product.sellerId) ? '卖家回复' : '回复' }}
              </span>
              <span>{{ displayName(reply.userId) }}</span>
              <span v-if="reply.createTime" class="review-time">{{ reply.createTime }}</span>
            </div>
            <div class="review-actions">
              <el-button
                v-if="canDeleteReview(reply)"
                link
                type="danger"
                @click="handleDeleteReview(reply)"
              >
                删除
              </el-button>
              <el-button link type="danger" @click="openReviewReport(reply)">举报评价</el-button>
            </div>
          </div>
          <p class="review-content">{{ reply.content }}</p>
        </div>
      </div>
    </el-card>

    <div class="bottom-bar">
      <div class="bottom-bar-inner">
        <el-button round @click="handleFavorite">收藏</el-button>
        <el-button round @click="handleChat">私信</el-button>
        <el-button round @click="reportVisible = true">举报</el-button>
        <el-button type="primary" round class="buy-btn" @click="handleBuy">立即购买</el-button>
      </div>
    </div>

    <el-dialog v-model="replyVisible" title="回复评价" width="420px" :close-on-click-modal="false">
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="4"
        placeholder="请输入回复内容"
        maxlength="500"
        show-word-limit
      />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replySubmitting" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewReportVisible" title="举报评价" width="420px">
      <el-form label-width="80px">
        <el-form-item label="举报类型">
          <el-select v-model="reviewReportForm.reportType" style="width: 100%">
            <el-option
              v-for="item in REVIEW_REPORT_TYPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="举报原因">
          <el-input
            v-model="reviewReportForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请描述举报原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewReportVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReviewReport">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reportVisible" title="举报商品" width="420px">
      <el-form label-width="80px">
        <el-form-item label="举报类型">
          <el-select v-model="reportForm.reportType" style="width: 100%">
            <el-option
              v-for="item in PRODUCT_REPORT_TYPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="举报原因">
          <el-input v-model="reportForm.reason" type="textarea" :rows="3" placeholder="请描述举报原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReport">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.detail {
  margin: calc(-1 * var(--page-padding));
  margin-bottom: 0;
  padding-bottom: 88px;
}

.carousel {
  border-radius: 0;
  overflow: hidden;
}

.carousel :deep(.el-carousel__container) {
  border-radius: 0 0 var(--card-radius) var(--card-radius);
}

.banner {
  width: 100%;
  height: 360px;
  object-fit: cover;
}

.block {
  margin: 16px var(--page-padding) 0;
}

.product-title {
  margin: 0 0 12px;
  font-size: 22px;
  font-weight: 700;
  line-height: 1.4;
  color: var(--text-primary);
}

.product-meta {
  margin-top: 8px;
  font-size: 13px;
  color: var(--text-muted);
}

.product-desc {
  margin: 0;
  font-size: 15px;
  line-height: 1.7;
  color: var(--text-secondary);
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.price {
  font-size: 28px;
  color: var(--theme-danger);
  font-weight: 700;
}

.origin {
  text-decoration: line-through;
  color: var(--text-muted);
  font-size: 14px;
}

.seller {
  display: flex;
  align-items: center;
  gap: 12px;
}

.seller-name {
  font-weight: 600;
  color: var(--text-primary);
}

.seller-sub {
  color: var(--text-muted);
  font-size: 13px;
}

.review-item {
  border-bottom: 1px solid var(--border-light);
  padding: 14px 0;
}

.review-item:last-child {
  border-bottom: none;
}

.review-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.review-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.review-user {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.review-time {
  font-size: 12px;
  color: var(--text-muted);
}

.review-content {
  margin: 8px 0 0;
  line-height: 1.6;
  color: var(--text-secondary);
}

.review-reply {
  margin: 12px 0 0 40px;
  padding: 12px 14px;
  background: var(--page-bg);
  border-radius: var(--card-radius-sm);
  border-left: 3px solid var(--th-gold-500);
}

.reply-label {
  font-size: 12px;
  color: var(--th-navy-600);
  font-weight: 600;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 90;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(12px);
  border-top: 1px solid var(--border-light);
  box-shadow: 0 -4px 24px rgba(15, 39, 68, 0.08);
  padding: 12px var(--page-padding) calc(12px + env(safe-area-inset-bottom));
}

.bottom-bar-inner {
  max-width: var(--content-max);
  margin: 0 auto;
  display: flex;
  gap: 10px;
  align-items: center;
}

.buy-btn {
  flex: 1;
  max-width: 200px;
  margin-left: auto;
  background: linear-gradient(135deg, var(--th-navy-700), var(--th-navy-600)) !important;
  border: none !important;
  font-weight: 600;
}

@media (max-width: 640px) {
  .bottom-bar-inner {
    flex-wrap: wrap;
  }

  .buy-btn {
    flex: 1 1 100%;
    max-width: none;
    margin-left: 0;
  }
}
</style>
