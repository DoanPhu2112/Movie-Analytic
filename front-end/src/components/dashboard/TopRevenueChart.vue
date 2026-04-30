<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import DashboardCard from './DashboardCard.vue'
import type { MovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'
import { formatVnd } from '@/utils/analyticsFormat'

const props = defineProps<{
  movies: MovieAnalyticsSeed[]
}>()

const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null

const rankedMovies = computed(() => [...props.movies].sort((a, b) => a.revenue - b.revenue))

function renderChart() {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)
  chart.setOption({
    grid: { top: 18, right: 28, bottom: 20, left: 108 },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params: unknown) => {
        const item = Array.isArray(params) ? params[0] : undefined
        if (!item || typeof item !== 'object') return ''
        const value = 'value' in item ? Number(item.value) : 0
        const name = 'name' in item ? String(item.name) : ''
        return `<strong>${name}</strong><br/>Revenue: ${formatVnd(value)}`
      },
    },
    xAxis: {
      type: 'value',
      axisLabel: { formatter: (value: number) => formatVnd(value).replace(' VND', '') },
      splitLine: { lineStyle: { color: '#edf0f7' } },
    },
    yAxis: {
      type: 'category',
      data: rankedMovies.value.map(movie => movie.shortTitle),
      axisLabel: { color: '#455066', fontWeight: 700 },
      axisTick: { show: false },
    },
    series: [
      {
        name: 'Revenue',
        type: 'bar',
        data: rankedMovies.value.map(movie => movie.revenue),
        barWidth: 18,
        itemStyle: {
          borderRadius: [0, 12, 12, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#f59e0b' },
            { offset: 1, color: '#ef4444' },
          ]),
        },
      },
    ],
  })
}

function resizeChart() {
  chart?.resize()
}

onMounted(() => {
  renderChart()
  window.addEventListener('resize', resizeChart)
})

watch(
  rankedMovies,
  movies => {
    chart?.setOption({
      yAxis: { data: movies.map(movie => movie.shortTitle) },
      series: [{ data: movies.map(movie => movie.revenue) }],
    })
  },
  { deep: true },
)

onBeforeUnmount(() => {
  chart?.dispose()
  window.removeEventListener('resize', resizeChart)
})
</script>

<template>
  <DashboardCard
    eyebrow="Ranking"
    title="Top revenue movies"
    subtitle="A quick read on which films are carrying the box office."
  >
    <div ref="chartRef" class="chart"></div>
  </DashboardCard>
</template>

<style scoped>
.chart {
  width: 100%;
  height: clamp(320px, 44vw, 460px);
}
</style>
