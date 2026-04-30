<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import DashboardCard from './DashboardCard.vue'
import type { MovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'

const props = defineProps<{
  periodLabel: string
  trendLabels: string[]
  movies: MovieAnalyticsSeed[]
}>()

const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null

const movies = computed(() => [...props.movies].sort((a, b) => b.revenue - a.revenue).slice(0, 4))

function renderChart() {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)
  chart.setOption({
    color: ['#ef4444', '#0f766e', '#2563eb', '#f59e0b'],
    grid: { top: 58, right: 24, bottom: 34, left: 58 },
    legend: { top: 4, textStyle: { color: '#4b5563', fontWeight: 700 } },
    tooltip: {
      trigger: 'axis',
      valueFormatter: (value: number) => `${value.toLocaleString('en-US')}M VND`,
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.trendLabels,
      axisLabel: { color: '#455066', fontWeight: 700 },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: (value: number) => `${value}M` },
      splitLine: { lineStyle: { color: '#edf0f7' } },
    },
    series: movies.value.map(movie => ({
      name: movie.shortTitle,
      type: 'line',
      smooth: true,
      symbolSize: 8,
      lineStyle: { width: 4 },
      areaStyle: { opacity: 0.08 },
      data: movie.dailyRevenue,
    })),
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
  [() => props.trendLabels, movies],
  ([labels, value]) => {
    chart?.setOption({
      xAxis: { data: labels },
      series: value.map(movie => ({
        name: movie.shortTitle,
        type: 'line',
        smooth: true,
        symbolSize: 8,
        lineStyle: { width: 4 },
        areaStyle: { opacity: 0.08 },
        data: movie.dailyRevenue,
      })),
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
    wide
    eyebrow="Momentum"
    title="Revenue rhythm"
    :subtitle="`${periodLabel} view, spaced by real dates so the trend feels closer to how the business reads time.`"
  >
    <div ref="chartRef" class="chart"></div>
  </DashboardCard>
</template>

<style scoped>
.chart {
  width: 100%;
  height: clamp(340px, 48vw, 480px);
}
</style>
