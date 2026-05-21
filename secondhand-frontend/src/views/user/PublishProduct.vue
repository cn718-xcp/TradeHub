<script setup lang="ts">

import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import { ElMessage, ElMessageBox } from 'element-plus'

import { Plus } from '@element-plus/icons-vue'

import type { UploadFile, UploadFiles, UploadUserFile } from 'element-plus'

import { getAiContentGenerate, getAiPricingSuggest } from '../../api/ai'

import { uploadFile } from '../../api/file'

import { createProduct, getCategoryList, type Category, type Product } from '../../api/product'
import {
  buildCategoryCascaderOptions,
  buildCategoryLookup,
  formatCategoryPath,
  partitionCategories,
} from '../../utils/category'

const router = useRouter()

const level1Categories = ref<Category[]>([])
const childrenMap = ref(new Map<number, Category[]>())
const categoryLookup = computed(() =>
  buildCategoryLookup(level1Categories.value, childrenMap.value),
)
const cascaderOptions = computed(() =>
  buildCategoryCascaderOptions(level1Categories.value, childrenMap.value),
)
const cascaderProps = { emitPath: false, expandTrigger: 'hover' as const }

const imageUrls = ref<string[]>([])

const fileUrlMap = ref<Map<string, string>>(new Map())

const uploadingUids = ref<Set<string>>(new Set())

const loading = ref(false)

const aiLoading = ref(false)



const form = reactive<Product>({

  categoryId: undefined,

  title: '',

  description: '',

  price: 0,

  originalPrice: 0,

  stock: 1,

  location: '',

  coverImage: '',

})

const selectedCategoryPath = computed(() =>
  formatCategoryPath(
    form.categoryId != null ? categoryLookup.value.get(form.categoryId) : undefined,
    categoryLookup.value,
  ),
)

type PricingField = 'title' | 'category' | 'description' | 'originalPrice'

const PRICING_FIELD_LABELS: Record<PricingField, string> = {
  title: '商品标题',
  category: '商品分类',
  description: '商品描述（成色、使用情况等）',
  originalPrice: '原价（购入价）',
}

const pricingGuidance = computed(() => {
  const missingRequired: PricingField[] = []
  const missingRecommended: PricingField[] = []

  if (!form.title?.trim()) missingRequired.push('title')
  if (!form.categoryId) missingRequired.push('category')
  if (!form.description?.trim()) missingRecommended.push('description')
  if (!form.originalPrice || form.originalPrice <= 0) missingRecommended.push('originalPrice')

  const labelOf = (fields: PricingField[]) => fields.map((f) => PRICING_FIELD_LABELS[f]).join('、')

  let tip = ''
  let tipLevel: 'info' | 'warning' | 'success' = 'info'
  if (missingRequired.length > 0) {
    tip = `请先填写${labelOf(missingRequired)}，再使用 AI 定价，结果会更可靠`
    tipLevel = 'warning'
  } else if (missingRecommended.length > 0) {
    tip = `温馨提示：补充${labelOf(missingRecommended)}后估价更准确；信息不全时结果仅供参考`
    tipLevel = 'info'
  } else {
    tip = '信息已较完整，可获取较准确的 AI 定价建议'
    tipLevel = 'success'
  }

  return { missingRequired, missingRecommended, tip, tipLevel }
})

const fileUid = (uid: string | number) => String(uid)

const syncImageUrls = (fileList: UploadUserFile[]) => {
  imageUrls.value = fileList
    .map((item) => fileUrlMap.value.get(fileUid(item.uid ?? '')))
    .filter((url): url is string => Boolean(url))
  form.coverImage = imageUrls.value[0] || ''
}

const handleRemove = (file: UploadFile, fileList: UploadFiles) => {
  const uid = fileUid(file.uid)
  fileUrlMap.value.delete(uid)
  uploadingUids.value.delete(uid)
  syncImageUrls(fileList)
}

const handleUploadChange = async (file: UploadFile, fileList: UploadFiles) => {
  const uid = fileUid(file.uid)

  if (!fileList.some((item) => fileUid(item.uid ?? '') === uid)) {
    handleRemove(file, fileList)
    return
  }

  if (!file.raw || fileUrlMap.value.has(uid) || uploadingUids.value.has(uid)) {
    return
  }

  uploadingUids.value.add(uid)
  try {
    const res = await uploadFile(file.raw)
    const url = res.data?.url
    if (!url) {
      ElMessage.error('图片上传失败')
      return
    }
    fileUrlMap.value.set(uid, url)
    syncImageUrls(fileList)
  } finally {
    uploadingUids.value.delete(uid)
  }
}



const aiGenerateContent = async () => {

  aiLoading.value = true

  try {

    const res = await getAiContentGenerate({

      title: form.title || '二手商品',

      categoryName: selectedCategoryPath.value,

      keyFeatures: form.description || form.title || '成色良好',

      condition: '95新',

      style: 2,

    })

    const aiData = res.data
    if (!aiData) {
      ElMessage.warning('AI 未返回文案')
      return
    }

    form.title = aiData.optimizedTitle ?? form.title
    form.description = aiData.description ?? form.description

    const tagHint = aiData.tags ? `，标签：${aiData.tags}` : ''
    ElMessage.success(`AI 文案已生成${tagHint}`)

  } finally {

    aiLoading.value = false

  }

}



const aiSuggestPrice = async () => {
  const { missingRequired, missingRecommended } = pricingGuidance.value

  if (missingRequired.length > 0) {
    const labels = missingRequired.map((f) => PRICING_FIELD_LABELS[f]).join('、')
    ElMessage.warning(`请先填写${labels}，再使用 AI 定价`)
    return
  }

  if (missingRecommended.length > 0) {
    const labels = missingRecommended.map((f) => PRICING_FIELD_LABELS[f]).join('、')
    try {
      await ElMessageBox.confirm(
        `当前尚未填写：${labels}。\n信息不完整时，AI 估价可能偏差较大，建议补充后再试。\n\n是否仍要继续获取定价参考？`,
        'AI 定价提示',
        {
          type: 'warning',
          confirmButtonText: '仍要估价',
          cancelButtonText: '先去补充',
          distinguishCancelAndClose: true,
        },
      )
    } catch {
      return
    }
  }

  aiLoading.value = true

  try {

    const res = await getAiPricingSuggest({

      title: form.title || '',

      description: form.description,

      categoryId: form.categoryId,

      categoryName: selectedCategoryPath.value,

      originalPrice: form.originalPrice,

      location: form.location,

      expectedPrice: form.price,

    })

    const aiData = res.data
    if (!aiData || aiData.suggestedPrice == null) {
      ElMessage.warning('AI 未返回定价建议')
      return
    }

    form.price = aiData.suggestedPrice
    const range =
      aiData.minPrice != null && aiData.maxPrice != null
        ? `（区间 ￥${aiData.minPrice} - ￥${aiData.maxPrice}）`
        : ''
    ElMessage.success(`建议售价：￥${aiData.suggestedPrice}${range}`)

  } finally {

    aiLoading.value = false

  }

}



const submit = async () => {

  loading.value = true

  try {

    if (!form.title?.trim()) {
      ElMessage.warning('请填写商品标题')
      return
    }
    if (!form.categoryId) {
      ElMessage.warning('请选择分类')
      return
    }

    await createProduct({
      ...form,
      coverImage: imageUrls.value[0] || form.coverImage,
      status: 0,
      auditStatus: 0,
    })

    ElMessage.success('发布成功，AI 将先自动审核，存疑项由管理员复核')
    await router.replace({ path: '/user/my-products', query: { tab: 'pending' } })

  } finally {

    loading.value = false

  }

}



onMounted(async () => {
  const res = await getCategoryList()
  const { level1, childrenMap: map } = partitionCategories(res.data || [])
  level1Categories.value = level1
  childrenMap.value = map
})

</script>



<template>

  <div class="publish th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">发布闲置</h1>
      <p class="th-page-subtitle">填写商品信息，开启您的 TradeHub 交易</p>
    </div>
    <el-card shadow="hover">

      <el-form label-width="88px">

        <el-form-item label="商品图片">

          <el-upload
            :auto-upload="false"
            list-type="picture-card"
            multiple
            :on-change="handleUploadChange"
            :on-remove="handleRemove"
          >

            <el-icon><Plus /></el-icon>

          </el-upload>

        </el-form-item>

        <el-form-item label="分类" class="category-form-item">
          <div class="category-picker">
            <el-cascader
              v-model="form.categoryId"
              :options="cascaderOptions"
              :props="cascaderProps"
              placeholder="先选大类，再选细分类别"
              clearable
              filterable
              class="category-cascader"
            />
            <p v-if="selectedCategoryPath" class="category-selected">
              已选：<span>{{ selectedCategoryPath }}</span>
            </p>
            <p v-else class="category-tip">有子分类时需选到具体细分类别；无子分类时可直接选大类</p>
          </div>
        </el-form-item>

        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>

        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>

        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" /></el-form-item>

        <el-form-item label="原价"><el-input-number v-model="form.originalPrice" :min="0" /></el-form-item>

        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="1" /></el-form-item>

        <el-form-item label="位置"><el-input v-model="form.location" /></el-form-item>

        <el-form-item class="ai-actions-item">

          <div class="ai-actions">
            <el-space wrap>
              <el-button :loading="aiLoading" @click="aiGenerateContent">AI 帮我写文案</el-button>
              <el-button :loading="aiLoading" @click="aiSuggestPrice">AI 定价建议</el-button>
              <el-button type="primary" :loading="loading" @click="submit">提交发布</el-button>
            </el-space>
            <p class="ai-pricing-tip" :class="`ai-pricing-tip--${pricingGuidance.tipLevel}`">
              {{ pricingGuidance.tip }}
            </p>
          </div>

        </el-form-item>

      </el-form>

    </el-card>

  </div>

</template>



<style scoped>

.publish {
  max-width: 840px;
  margin: 0 auto;
}

.category-picker {
  width: 100%;
}

.category-cascader {
  width: 100%;
}

.category-selected {
  margin: 8px 0 0;
  font-size: 13px;
  color: var(--el-text-color-regular);
}

.category-selected span {
  color: var(--el-color-primary);
  font-weight: 500;
}

.category-tip {
  margin: 8px 0 0;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  line-height: 1.5;
}

.ai-actions {
  width: 100%;
}

.ai-pricing-tip {
  margin: 10px 0 0;
  font-size: 12px;
  line-height: 1.6;
}

.ai-pricing-tip--warning {
  color: var(--el-color-warning);
}

.ai-pricing-tip--info {
  color: var(--el-text-color-secondary);
}

.ai-pricing-tip--success {
  color: var(--el-color-success);
}

</style>

