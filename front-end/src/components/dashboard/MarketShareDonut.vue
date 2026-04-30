<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import DashboardCard from './DashboardCard.vue'
import type { MovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'
import { formatPercent, formatVnd } from '@/utils/analyticsFormat'

const props = defineProps<{
  movies: MovieAnalyticsSeed[]
}>()

const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null

const pieData = computed(() => {
  const totalRevenue = props.movies.reduce((sum, movie) => sum + movie.revenue, 0)
  const topMovies = [...props.movies].sort((a, b) => b.revenue - a.revenue).slice(0, 5)
  const remainingRevenue = totalRevenue - topMovies.reduce((sum, movie) => sum + movie.revenue, 0)

  return [
    ...topMovies.map(movie => ({ value: movie.revenue, name: movie.shortTitle })),
    { value: remainingRevenue, name: 'Others' },
  ]
})

function renderChart() {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)
  chart.setOption({
    color: ['#f97316', '#0f766e', '#2563eb', '#d946ef', '#84cc16', '#cbd5e1'],
    tooltip: {
      trigger: 'item',
      formatter: (item: { name: string; value: number; percent: number }) =>
        `<strong>${item.name}</strong><br/>${formatVnd(item.value)}<br/>Share: ${formatPercent(item.percent)}`,
    },
    legend: {
      bottom: 0,
      type: 'scroll',
      textStyle: { color: '#4b5563', fontWeight: 700 },
    },
    series: [
      {
        name: 'Revenue share',
        type: 'pie',
        radius: ['48%', '72%'],
        center: ['50%', '43%'],
        avoidLabelOverlap: true,
        label: { formatter: '{b}\n{d}%', color: '#25324a', fontWeight: 800 },
        data: pieData.value,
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
  pieData,
  data => {
    chart?.setOption({ series: [{ data }] })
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
    eyebrow="Share"
    title="Revenue market share"
    subtitle="See how much of the box office belongs to the leading titles."
  >
    <div ref="chartRef" class="chart"></div>
  </DashboardCard>
</template>

<style scoped>
.chart {
  width: 100%;
  height: clamp(320px, 44vw, 430px);
}
</style>
