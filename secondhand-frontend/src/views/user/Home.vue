<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getCategoryList, getProductList, type Category, type Product } from '../../api/product'
import { getChildCategoryIds, partitionCategories } from '../../utils/category'
import { toIdString } from '../../utils/id'

const router = useRouter()

const loading = ref(false)
const keyword = ref('')
const activeParentId = ref<number | undefined>(undefined)
const activeCategoryId = ref<number | undefined>(undefined)
const level1Categories = ref<Category[]>([])
const childrenMap = ref(new Map<number, Category[]>())
const products = ref<Product[]>([])
const visibleCount = ref(12)

const activeChildren = computed(() =>
  activeParentId.value != null ? childrenMap.value.get(activeParentId.value) ?? [] : [],
)

const showSubCategoryRow = computed(() => activeChildren.value.length > 0)

const loadCategories = async () => {
  const res = await getCategoryList()
  const { level1, childrenMap: map } = partitionCategories(res.data || [])
  level1Categories.value = level1
  childrenMap.value = map
}

const filterProductsByParent = (list: Product[], parentId: number) => {
  const allowed = new Set([parentId, ...getChildCategoryIds(childrenMap.value, parentId)])
  return list.filter((item) => item.categoryId != null && allowed.has(item.categoryId))
}

const loadProducts = async () => {
  loading.value = true
  try {
    const parentId = activeParentId.value
    const categoryId = activeCategoryId.value
    const children = parentId != null ? childrenMap.value.get(parentId) ?? [] : []
    const filterByParentOnly = parentId != null && categoryId == null && children.length > 0

    const res = await getProductList({
      keyword: keyword.value || undefined,
      categoryId: filterByParentOnly ? undefined : categoryId,
    })

    let list = res.data || []
    if (filterByParentOnly && parentId != null) {
      list = filterProductsByParent(list, parentId)
    }

    products.value = list
    visibleCount.value = 12
  } finally {
    loading.value = false
  }
}

const selectAllCategories = () => {
  activeParentId.value = undefined
  activeCategoryId.value = undefined
  loadProducts()
}

const selectLevel1 = (item: Category) => {
  const id = item.id
  if (id == null) return

  activeParentId.value = id
  const children = childrenMap.value.get(id) ?? []
  activeCategoryId.value = children.length > 0 ? undefined : id
  loadProducts()
}

const selectLevel2 = (item: Category) => {
  activeParentId.value = item.parentId
  activeCategoryId.value = item.id
  loadProducts()
}

const selectParentAll = () => {
  if (activeParentId.value == null) return
  activeCategoryId.value = undefined
  loadProducts()
}

const loadMore = () => {
  visibleCount.value += 8
}

onMounted(async () => {
  await Promise.all([loadCategories(), loadProducts()])
})
</script>

<template>
  <div class="home th-page">
    <section class="hero">
      <div class="hero-content">
        <h1 class="hero-title">发现优质二手好物</h1>
        <p class="hero-sub">TradeHub 专业交易平台 · 安全 · 高效 · 可信</p>
        <div class="search-wrap">
          <el-input
            v-model="keyword"
            placeholder="搜索商品、品牌或关键词"
            clearable
            size="large"
            class="search-input"
            @keyup.enter="loadProducts"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" @click="loadProducts">搜索</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </section>

    <el-card shadow="never" class="category-wrap">
      <div class="category-section">
        <span class="category-label">大类</span>
        <el-scrollbar>
          <div class="category-row">
            <el-tag
              :effect="activeParentId == null && activeCategoryId == null ? 'dark' : 'plain'"
              round
              @click="selectAllCategories"
            >
              全部
            </el-tag>
            <el-tag
              v-for="item in level1Categories"
              :key="item.id"
              :effect="activeParentId === item.id ? 'dark' : 'plain'"
              round
              @click="selectLevel1(item)"
            >
              {{ item.name }}
            </el-tag>
          </div>
        </el-scrollbar>
      </div>

      <div v-if="showSubCategoryRow" class="category-section sub-section">
        <span class="category-label">细分</span>
        <el-scrollbar>
          <div class="category-row">
            <el-tag
              :effect="activeCategoryId == null ? 'dark' : 'plain'"
              round
              size="small"
              type="info"
              @click="selectParentAll"
            >
              全部
            </el-tag>
            <el-tag
              v-for="item in activeChildren"
              :key="item.id"
              :effect="activeCategoryId === item.id ? 'dark' : 'plain'"
              round
              size="small"
              @click="selectLevel2(item)"
            >
              {{ item.name }}
            </el-tag>
          </div>
        </el-scrollbar>
      </div>
    </el-card>

    <div class="products-header">
      <h2 class="section-title">精选商品</h2>
      <span class="product-count">{{ products.length }} 件在售</span>
    </div>

    <el-row :gutter="20" v-loading="loading">
      <el-col
        v-for="item in products.slice(0, visibleCount)"
        :key="item.id"
        :xs="24"
        :sm="12"
        :md="8"
        :lg="6"
      >
        <el-card
          class="th-product-card product-card"
          shadow="hover"
          @click="() => { const id = toIdString(item.id); if (id) router.push(`/user/product/${id}`) }"
        >
          <div class="cover-wrap">
            <img class="cover" :src="item.coverImage || 'https://picsum.photos/300/220'" alt="cover" />
          </div>
          <div class="title">{{ item.title || '未命名商品' }}</div>
          <div class="meta">
            <span class="price">￥{{ item.price ?? 0 }}</span>
            <span class="location">{{ item.location || '未知位置' }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="load-more">
      <el-button
        v-if="visibleCount < products.length"
        type="primary"
        plain
        round
        @click="loadMore"
      >
        加载更多商品
      </el-button>
      <el-empty v-else-if="products.length === 0" description="暂无商品，换个关键词试试" />
    </div>
  </div>
</template>

<style scoped>
.home {
  margin: calc(-1 * var(--page-padding));
  margin-bottom: 0;
}

.hero {
  background: linear-gradient(135deg, var(--th-navy-800) 0%, var(--th-navy-700) 50%, var(--th-navy-600) 100%);
  padding: 40px var(--page-padding) 48px;
  position: relative;
  overflow: hidden;
}

.hero::after {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 60%;
  height: 200%;
  background: radial-gradient(ellipse, rgba(201, 162, 39, 0.15) 0%, transparent 70%);
  pointer-events: none;
}

.hero-content {
  max-width: 640px;
  position: relative;
  z-index: 1;
}

.hero-title {
  margin: 0;
  font-size: clamp(24px, 4vw, 32px);
  font-weight: 700;
  color: #fff;
  letter-spacing: -0.02em;
}

.hero-sub {
  margin: 10px 0 24px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.75);
}

.search-wrap {
  max-width: 520px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 10px 0 0 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.search-input :deep(.el-input-group__append) {
  border-radius: 0 10px 10px 0;
  box-shadow: none;
}

.search-input :deep(.el-input-group__append .el-button) {
  border-radius: 0 10px 10px 0;
  background: var(--th-gold-500);
  border-color: var(--th-gold-500);
  color: var(--th-navy-900);
  font-weight: 600;
}

.search-input :deep(.el-input-group__append .el-button:hover) {
  background: var(--th-gold-400);
  border-color: var(--th-gold-400);
}

.category-wrap {
  margin: 20px var(--page-padding) 0;
}

.category-section {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.category-section + .category-section {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px dashed var(--border);
}

.category-label {
  flex-shrink: 0;
  width: 40px;
  padding-top: 6px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.category-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding-bottom: 4px;
}

.products-header {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin: 24px var(--page-padding) 16px;
  padding: 0 4px;
}

.section-title {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.product-count {
  font-size: 13px;
  color: var(--text-muted);
}

.el-row {
  padding: 0 var(--page-padding);
}

.product-card {
  margin-bottom: 20px;
}

.cover-wrap {
  overflow: hidden;
  border-radius: var(--card-radius-sm);
}

.load-more {
  display: flex;
  justify-content: center;
  padding: 28px var(--page-padding) 8px;
}
</style>
