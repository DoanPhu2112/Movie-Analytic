<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import DashboardCard from './DashboardCard.vue'
import type { MovieAnalyticsSeed } from '@/data/movieAnalyticsSeed'
import { formatNumber, formatVnd, safeDivide } from '@/utils/analyticsFormat'

const props = defineProps<{
  movies: MovieAnalyticsSeed[]
}>()

const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null

const scatterData = computed(() =>
  props.movies.map(movie => [
    movie.ticketCount,
    movie.revenue,
    movie.showtimeCount,
    movie.shortTitle,
  ]),
)

function renderChart() {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)
  chart.setOption({
    grid: { top: 28, right: 28, bottom: 54, left: 72 },
    tooltip: {
      trigger: 'item',
      formatter: (item: { data: [number, number, number, string] }) => {
        const [tickets, revenue, showtimes, title] = item.data
        return [
          `<strong>${title}</strong>`,
          `Revenue: ${formatVnd(revenue)}`,
          `Tickets: ${formatNumber(tickets)}`,
          `Showtimes: ${formatNumber(showtimes)}`,
          `Avg ticket: ${formatVnd(safeDivide(revenue, tickets))}`,
        ].join('<br/>')
      },
    },
    xAxis: {
      name: 'Tickets',
      type: 'value',
      axisLabel: { formatter: (value: number) => `${Math.round(value / 1000)}k` },
      splitLine: { lineStyle: { color: '#edf0f7' } },
    },
    yAxis: {
      name: 'Revenue',
      type: 'value',
      axisLabel: { formatter: (value: number) => formatVnd(value).replace(' VND', '') },
      splitLine: { lineStyle: { color: '#edf0f7' } },
    },
    series: [
      {
        name: 'Movies',
        type: 'scatter',
        symbolSize: (data: [number, number, number]) => Math.max(18, Math.min(58, data[2] / 50)),
        data: scatterData.value,
        label: {
          show: true,
          formatter: (item: { data: [number, number, number, string] }) => item.data[3],
          position: 'top',
          color: '#25324a',
          fontWeight: 800,
        },
        itemStyle: {
          color: 'rgba(37, 99, 235, 0.74)',
          borderColor: '#ffffff',
          borderWidth: 2,
          shadowBlur: 18,
          shadowColor: 'rgba(37, 99, 235, 0.24)',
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
  scatterData,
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
    wide
    eyebrow="Positioning"
    title="Revenue vs tickets"
    subtitle="Each bubble shows how audience size, revenue, and showtime support move together."
  >
    <div ref="chartRef" class="chart"></div>
  </DashboardCard>
</template>

<style scoped>
.chart {
  width: 100%;
  height: clamp(360px, 52vw, 500px);
}
</style>
