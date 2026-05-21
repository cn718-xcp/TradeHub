<script setup lang="ts">
import { computed } from 'vue'
import type { EntityId } from '../types/id'
import { useUserDisplayName } from '../composables/useUserDisplayName'
import { resolveMediaUrl } from '../utils/media'

const props = withDefaults(
  defineProps<{
    userId?: EntityId | null
    size?: number
  }>(),
  { size: 40 },
)

const { displayName, displayAvatar } = useUserDisplayName()

const letter = computed(() => displayName(props.userId).slice(0, 1))
const src = computed(() => resolveMediaUrl(displayAvatar(props.userId)))
</script>

<template>
  <el-avatar :size="size" :src="src">{{ letter }}</el-avatar>
</template>
