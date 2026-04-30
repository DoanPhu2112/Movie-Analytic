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

const movies = computed(() => [...props.movies]
  .map(movie => ({
    ...movie,
    revenuePerShowtime: safeDivide(movie.revenue, movie.showtimeCount),
    ticketsPerShowtime: safeDivide(movie.ticketCount, movie.showtimeCount),
  }))
  .sort((a, b) => b.revenuePerShowtime - a.revenuePerShowtime)
  .slice(0, 6))

function renderChart() {
  if (!chartRef.value) return

  chart = echarts.init(chartRef.value)
  chart.setOption({
    grid: { top: 44, right: 24, bottom: 78, left: 70 },
    legend: { top: 0, textStyle: { color: '#4b5563', fontWeight: 700 } },
    tooltip: {
      trigger: 'axis',
      formatter: (params: unknown) => {
        if (!Array.isArray(params)) return ''
        const movie = movies.value[params[0].dataIndex]
        if (!movie) return ''
        return [
          `<strong>${movie.shortTitle}</strong>`,
          `Revenue/show: ${formatVnd(movie.revenuePerShowtime)}`,
          `Tickets/show: ${movie.ticketsPerShowtime.toFixed(1)}`,
          `Showtimes: ${formatNumber(movie.showtimeCount)}`,
        ].join('<br/>')
      },
    },
    xAxis: {
      type: 'category',
      data: movies.value.map(movie => movie.shortTitle),
      axisLabel: { rotate: 30, color: '#455066', fontWeight: 700 },
      axisTick: { show: false },
    },
    yAxis: [
      {
        type: 'value',
        name: 'VND/show',
        axisLabel: { formatter: (value: number) => formatVnd(value).replace(' VND', '') },
        splitLine: { lineStyle: { color: '#edf0f7' } },
      },
      {
        type: 'value',
        name: 'Tickets/show',
        axisLabel: { formatter: (value: number) => value.toFixed(0) },
        splitLine: { show: false },
      },
    ],
    series: [
      {
        name: 'Revenue / show',
        type: 'bar',
        data: movies.value.map(movie => movie.revenuePerShowtime),
        itemStyle: { borderRadius: [12, 12, 0, 0], color: '#f97316' },
      },
      {
        name: 'Tickets / show',
        type: 'line',
        yAxisIndex: 1,
        data: movies.value.map(movie => Number(movie.ticketsPerShowtime.toFixed(1))),
        smooth: true,
        symbolSize: 10,
        lineStyle: { width: 4, color: '#0f766e' },
        itemStyle: { color: '#0f766e' },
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
  movies,
  value => {
    chart?.setOption({
      xAxis: { data: value.map(movie => movie.shortTitle) },
      series: [
        { data: value.map(movie => movie.revenuePerShowtime) },
        { data: value.map(movie => Number(movie.ticketsPerShowtime.toFixed(1))) },
      ],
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
    eyebrow="Efficiency"
    title="Showtime performance"
    subtitle="Spot titles that make each screening work harder."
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
