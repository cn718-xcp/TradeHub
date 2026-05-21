<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getFavoriteList, removeFavorite, type Favorite } from '../../api/interaction'
import { ElMessage } from 'element-plus'
import type { EntityId } from '../../types/id'

const router = useRouter()
const loading = ref(false)
const list = ref<Favorite[]>([])

const load = async () => {
  loading.value = true
  try {
    const res = await getFavoriteList()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

const goDetail = (productId: EntityId) => {
  router.push(`/user/product/${productId}`)
}

const handleRemove = async (productId: EntityId) => {
  await removeFavorite(productId)
  ElMessage.success('已取消收藏')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="th-page">
    <div class="th-page-header">
      <h1 class="th-page-title">我的收藏</h1>
      <p class="th-page-subtitle">您收藏的优质商品</p>
    </div>
    <el-card shadow="hover" v-loading="loading">
      <el-empty v-if="list.length === 0" description="暂无收藏" />
      <el-table v-else :data="list">
        <el-table-column prop="productId" label="商品 ID" width="100" />
        <el-table-column prop="createTime" label="收藏时间" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-space>
              <el-button size="small" type="primary" @click="goDetail(row.productId)">查看</el-button>
              <el-button size="small" type="danger" @click="handleRemove(row.productId)">取消收藏</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

