<script setup lang="ts">
import * as echarts from 'echarts'
import { onMounted, onUnmounted, shallowRef, watch } from 'vue'
import type { StatisticsTrendVO } from '../api/admin'

const props = withDefaults(
  defineProps<{
    data?: StatisticsTrendVO | null
    loading?: boolean
    height?: number
  }>(),
  {
    data: null,
    loading: false,
    height: 320,
  },
)

const chartRef = shallowRef<HTMLDivElement | null>(null)
let chart: echarts.ECharts | null = null
let resizeObserver: ResizeObserver | null = null

const toNumbers = (values?: Array<number | string | null>) =>
  (values ?? []).map((v) => Number(v ?? 0))

const buildOption = (): echarts.EChartsOption => {
  const trend = props.data
  const dates = trend?.dates ?? []

  return {
    color: ['#1a3a5c', '#2d6a4f', '#c9a227', '#c0392b'],
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' },
    },
    legend: {
      data: ['新增用户', '新增商品', '新增订单', '交易额'],
      bottom: 0,
    },
    grid: {
      left: 48,
      right: 56,
      top: 24,
      bottom: 48,
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
    },
    yAxis: [
      {
        type: 'value',
        name: '数量',
        minInterval: 1,
      },
      {
        type: 'value',
        name: '交易额(元)',
        axisLabel: {
          formatter: (value: number) =>
            value >= 10000 ? `${(value / 10000).toFixed(1)}万` : String(value),
        },
      },
    ],
    series: [
      {
        name: '新增用户',
        type: 'line',
        smooth: true,
        showSymbol: true,
        data: toNumbers(trend?.newUsers),
      },
      {
        name: '新增商品',
        type: 'line',
        smooth: true,
        showSymbol: true,
        data: toNumbers(trend?.newProducts),
      },
      {
        name: '新增订单',
        type: 'line',
        smooth: true,
        showSymbol: true,
        data: toNumbers(trend?.newOrders),
      },
      {
        name: '交易额',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        showSymbol: true,
        lineStyle: { type: 'dashed' },
        data: toNumbers(trend?.transactionAmounts),
      },
    ],
  }
}

const renderChart = () => {
  if (!chartRef.value) return
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  if (props.loading) {
    chart.showLoading({ text: '加载中...' })
    return
  }
  chart.hideLoading()
  chart.setOption(buildOption(), true)
}

const handleResize = () => chart?.resize()

onMounted(() => {
  renderChart()
  if (chartRef.value) {
    resizeObserver = new ResizeObserver(handleResize)
    resizeObserver.observe(chartRef.value)
  }
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  resizeObserver?.disconnect()
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
  chart = null
})

watch(
  () => [props.data, props.loading] as const,
  () => renderChart(),
  { deep: true },
)
</script>

<template>
  <div
    ref="chartRef"
    class="trend-chart"
    :style="{ height: `${height}px` }"
  />
</template>

<style scoped>
.trend-chart {
  width: 100%;
  min-width: 0;
}
</style>
