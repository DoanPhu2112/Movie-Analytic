<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import DashboardCard from './DashboardCard.vue'
import type { MovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'
import { formatNumber } from '@/utils/analyticsFormat'

const props = defineProps<{
  movies: MovieAnalyticsSeed[]
}>()

const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null

const rankedMovies = computed(() => [...props.movies].sort((a, b) => b.ticketCount - a.ticketCount).slice(0, 6))

function renderChart() {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)
  chart.setOption({
    grid: { top: 28, right: 20, bottom: 78, left: 54 },
    tooltip: {
      trigger: 'axis',
      formatter: (params: unknown) => {
        const item = Array.isArray(params) ? params[0] : undefined
        if (!item || typeof item !== 'object') return ''
        const value = 'value' in item ? Number(item.value) : 0
        const name = 'name' in item ? String(item.name) : ''
        return `<strong>${name}</strong><br/>Tickets: ${formatNumber(value)}`
      },
    },
    xAxis: {
      type: 'category',
      data: rankedMovies.value.map(movie => movie.shortTitle),
      axisLabel: { rotate: 32, color: '#455066', fontWeight: 700 },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: (value: number) => `${Math.round(value / 1000)}k` },
      splitLine: { lineStyle: { color: '#edf0f7' } },
    },
    series: [
      {
        name: 'Tickets',
        type: 'bar',
        data: rankedMovies.value.map(movie => movie.ticketCount),
        barWidth: 28,
        itemStyle: {
          borderRadius: [14, 14, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#14b8a6' },
            { offset: 1, color: '#2563eb' },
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
      xAxis: { data: movies.map(movie => movie.shortTitle) },
      series: [{ data: movies.map(movie => movie.ticketCount) }],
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
    eyebrow="Audience"
    title="Top ticket sellers"
    subtitle="Follow the films people are choosing most, even when revenue tells a different story."
  >
    <div ref="chartRef" class="chart"></div>
  </DashboardCard>
</template>

<style scoped>
.chart {
  width: 100%;
  height: clamp(300px, 42vw, 420px);
}
</style>
