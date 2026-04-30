<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { queryByTicketCount } from '@/api/services/ticket-count'
import type { Movie } from '@/api/types/movie'

const movies = ref<Movie[]>([])
const chartRef = ref<HTMLElement | null>(null)
let myChart: echarts.ECharts | null = null
const loading = ref(false)
const error = ref<string | null>(null)
let abortController: AbortController | null = null

const options: echarts.EChartsOption = {
  textStyle: { fontSize: 14 },
  title: { text: 'Ticket Count', left: 'center', textStyle: { fontSize: 18 } },
  tooltip: { trigger: 'axis', textStyle: { fontSize: 14 } },
  xAxis: { type: 'category', data: [], axisLabel: { fontSize: 14 } },
  yAxis: { type: 'value', axisLabel: { fontSize: 14 } },
  series: [{ name: 'Tickets', type: 'bar', data: [], itemStyle: { color: '#4f46e5' } }]
}

function initChart() {
  if (chartRef.value) {
    myChart = echarts.init(chartRef.value)
    myChart.setOption(options)
    window.addEventListener('resize', resizeChart)
  }
}

function resizeChart() {
  myChart?.resize()
}

async function fetchData() {
  loading.value = true
  error.value = null
  abortController = new AbortController()

  try {
    const data = await queryByTicketCount(abortController.signal)
    movies.value = data
    const categories = movies.value.map(movie => movie.title.slice(0, 10))
    const ticketCounts = movies.value.map(movie => movie.ticketCount)

    if (myChart) {
      myChart.setOption({
        xAxis: { data: categories },
        series: [{ data: ticketCounts }],
      })
    }
  } catch (e: any) {
    if (e.name === 'AbortError') return
    error.value = e.message || 'Failed to load ticket count data'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initChart()
  fetchData()
})

onBeforeUnmount(() => {
  if (myChart) {
    myChart.dispose()
    myChart = null
  }

  if (abortController) {
    abortController.abort()
  }

  window.removeEventListener('resize', resizeChart)
})
</script>

<template>
  <div>
    <div ref="chartRef" style="width:100%;height:400px;margin-bottom:16px;"></div>
    <div v-if="loading" class="text-center">Loading ticket count...</div>
    <div v-if="error" class="text-center text-red-600">{{ error }}</div>
  </div>
</template>
